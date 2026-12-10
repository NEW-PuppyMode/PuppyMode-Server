package com.umc.puppymode2.domain.cheer.service;

import com.umc.puppymode2.domain.cheer.converter.CheerConverter;
import com.umc.puppymode2.domain.cheer.dto.CheerSendRequestDTO;
import com.umc.puppymode2.domain.cheer.dto.CheerSendResponseDTO;
import com.umc.puppymode2.domain.cheer.entity.Cheer;
import com.umc.puppymode2.domain.cheer.entity.CheerTemplate;
import com.umc.puppymode2.domain.cheer.event.CheerReceivedEvent;
import com.umc.puppymode2.domain.cheer.exception.CheerErrorStatus;
import com.umc.puppymode2.domain.cheer.repository.CheerFriendshipRepository;
import com.umc.puppymode2.domain.cheer.repository.CheerRepository;
import com.umc.puppymode2.domain.cheer.repository.CheerTemplateRepository;
import com.umc.puppymode2.domain.friend.repository.FriendDrinkRecordProjection;
import com.umc.puppymode2.domain.friend.repository.FriendDrinkRecordRepository;
import com.umc.puppymode2.domain.friend.service.FriendStatusCalculator;
import com.umc.puppymode2.domain.user.entity.enums.UserStatus;
import com.umc.puppymode2.domain.user.repository.UserRepository;
import com.umc.puppymode2.global.exception.GeneralException;
import com.umc.puppymode2.global.util.TimeConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CheerCommandServiceImpl implements CheerCommandService {

    private final CheerRepository cheerRepository;
    private final CheerTemplateRepository cheerTemplateRepository;
    private final CheerFriendshipRepository cheerFriendshipRepository;
    private final FriendDrinkRecordRepository friendDrinkRecordRepository;
    private final UserRepository userRepository;
    private final CheerTimePolicy timePolicy;
    private final FriendStatusCalculator friendStatusCalculator;
    private final CheerConverter converter;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public CheerSendResponseDTO sendCheer(Long myUserId, Long friendUserId, CheerSendRequestDTO request) {

        ZonedDateTime nowKst = ZonedDateTime.now(TimeConstants.KST);
        LocalDate todayKst = nowKst.toLocalDate();
        LocalDate targetDate = request.getTargetDate();

        // 1. 나와 상대가 친구이고 상대가 NORMAL 이어야 한다.
        //    친구가 아닌 경우와 상대가 비활성인 경우를 같은 응답으로 처리해, 친구가 아닌 사람의 상태를 알려주지 않는다.
        //    (내가 나에게 보내는 경우도 친구 관계가 없으므로 여기서 걸린다)
        //    친구 관계 행은 공유 잠금으로 조회한다. 이 트랜잭션이 끝날 때까지 친구 삭제가 기다리므로,
        //    확인한 뒤 응원을 저장하기 전에 친구가 삭제되어 응원이 남는 경쟁 상태를 막는다. (CheerFriendshipRepository 참고)
        boolean isFriend = cheerFriendshipRepository.findWithSharedLock(
                Math.min(myUserId, friendUserId), Math.max(myUserId, friendUserId)).isPresent();
        if (!isFriend) {
            throw new GeneralException(CheerErrorStatus.NOT_FRIENDS);
        }
        userRepository.findById(friendUserId)
                .filter(user -> user.getStatus() == UserStatus.NORMAL)
                .orElseThrow(() -> new GeneralException(CheerErrorStatus.NOT_FRIENDS));

        // 차단하면 친구 관계가 삭제되므로 차단 관계는 위의 친구 확인에서 NOT_FRIENDS로 걸러진다. (별도 검사 불필요)

        // 2. 문구가 존재하고 활성이어야 한다.
        CheerTemplate template = cheerTemplateRepository.findByCheerTemplateIdAndActiveTrue(request.getTemplateId())
                .orElseThrow(() -> new GeneralException(CheerErrorStatus.TEMPLATE_NOT_FOUND));

        // 3. 응원 대상 날짜는 친구의 대표 기록 날짜(오늘 기록이 있으면 오늘, 없으면 어제)이고, 그 날 실제로 마셨어야 한다.
        //    클라이언트가 보낸 targetDate를 믿지 않고, 친구 목록과 같은 계산(FriendStatusCalculator)으로 서버가 다시 검증한다.
        //    예: 어제 마시고 오늘 미음주 기록을 남겼다면 대표 기록이 오늘(미음주)이므로 어제 날짜 응원도 거부한다.
        if (!timePolicy.isCheerableDate(todayKst, targetDate)
                || !targetDate.equals(cheerTargetDateOf(friendUserId, todayKst))) {
            throw new GeneralException(CheerErrorStatus.INVALID_TARGET_DATE);
        }

        // 4. 같은 날짜 건을 이미 보냈다면 409. 먼저 확인해 불필요한 INSERT 실패를 피하고,
        //    동시 요청은 아래 UNIQUE 위반 처리가 최종적으로 막는다.
        if (cheerRepository.existsBySenderIdAndReceiverIdAndTargetDate(myUserId, friendUserId, targetDate)) {
            throw new GeneralException(CheerErrorStatus.CHEER_ALREADY_SENT);
        }

        LocalDateTime expiresAt = timePolicy.calculateExpiresAt(nowKst);
        try {
            // 문구와 분류는 스냅샷으로 복사해 저장한다. (템플릿이 나중에 바뀌어도 받은 응원 표시는 그대로)
            Cheer saved = cheerRepository.saveAndFlush(Cheer.of(myUserId, friendUserId, template, targetDate, expiresAt));
            eventPublisher.publishEvent(new CheerReceivedEvent(friendUserId, myUserId, template.getCategory(), template.getMessage()));

            // 응원을 보낸 뒤 친구가 기록을 수정해(is_drink true -> false) 이 날짜에 음주 기록이 없어져도
            // 이미 보낸 응원은 그대로 유지한다. (여기서는 저장만 하고, 이후 DrinkHistory 변경을 따라가지 않는다)
            return converter.toSendDto(saved);
        } catch (DataIntegrityViolationException e) {
            // 더블탭·동시 요청으로 UNIQUE(sender_id, receiver_id, target_date)에 걸린 경우
            throw new GeneralException(CheerErrorStatus.CHEER_ALREADY_SENT);
        }
    }

    @Transactional
    @Override
    public void markAllReceivedAsRead(Long myUserId) {
        // 읽음 시각도 다른 시각 컬럼과 같은 기준(JVM 기본 타임존)으로 기록한다.
        cheerRepository.markAllAsRead(myUserId, LocalDateTime.now(), UserStatus.NORMAL);
    }

    // 친구의 대표 기록 기준 응원 대상 날짜. 대표 기록이 미음주이거나 어제·오늘 기록이 없으면 null.
    // 이미 보낸 날짜인지는 아래 중복 확인(409)에서 따로 걸러내므로 여기서는 보낸 날짜를 비워서 계산한다.
    // DrinkHistory에 (user_id, drink_date) 유니크가 없어 같은 날 행이 여러 개일 수 있으므로 하나라도 true면 마신 것으로 본다.
    private LocalDate cheerTargetDateOf(Long friendUserId, LocalDate todayKst) {
        List<FriendDrinkRecordProjection> records =
                friendDrinkRecordRepository.findRecords(List.of(friendUserId), List.of(todayKst.minusDays(1), todayKst));

        Map<LocalDate, Boolean> drinkByDate = new HashMap<>();
        for (FriendDrinkRecordProjection record : records) {
            drinkByDate.merge(record.getDrinkDate(), Boolean.TRUE.equals(record.getIsDrink()), Boolean::logicalOr);
        }
        return friendStatusCalculator.calculate(todayKst, drinkByDate, Set.of()).cheerTargetDate();
    }
}
