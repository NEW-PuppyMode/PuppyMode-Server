package com.umc.puppymode2.domain.friend.service;

import com.umc.puppymode2.domain.friend.dto.FriendCheerState;
import com.umc.puppymode2.domain.friend.dto.FriendDrinkStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

/**
 * 친구 한 명의 「음주 문구 상태」와 「응원하기 버튼 상태」를 계산한다. (#239 응원 보내기 정책)
 *
 * 한 줄에는 대표 기록 하나만 표기한다. 대표 기록은 가장 최근 날짜 기록으로,
 * 오늘 기록이 있으면 오늘(마심/안 마심 무관), 없으면 어제다.
 *
 * | 오늘 기록 | 어제 기록 | 문구                  | 버튼                          |
 * |-----------|-----------|-----------------------|-------------------------------|
 * | 마심      | 상관없음  | DRANK_TODAY           | ACTIVE / SENT (오늘 기록 기준) |
 * | 안 마심   | 상관없음  | NOT_DRANK             | DISABLED                      |
 * | 없음      | 마심      | DRANK_YESTERDAY       | ACTIVE / SENT (어제 기록 기준) |
 * | 없음      | 안 마심   | NOT_DRANK_YESTERDAY   | DISABLED                      |
 * | 없음      | 없음      | NONE                  | DISABLED                      |
 *
 * 응원 보내기 API도 이 계산의 응원 대상 날짜로 검증하므로, 목록에 보이는 버튼과 실제 허용 범위가 항상 같다.
 *
 * DB나 현재 시각에 의존하지 않는 순수 계산이라, 자정 경계 같은 규칙을 today 값만 바꿔가며 단위 테스트할 수 있다.
 */
@Component
public class FriendStatusCalculator {

    /**
     * @param today       KST 기준 오늘
     * @param drinkByDate 친구의 날짜별 음주 여부. 기록이 있는 날짜만 키로 존재하며,
     *                    값은 그 날짜에 is_drink = true 인 행이 하나라도 있는지다.
     *                    (하루에 행이 여러 개여도 하나라도 true면 마신 것으로 본다 — DrinkHistory 유니크 미확인 대비)
     * @param sentDates   내가 이 친구에게 이미 응원을 보낸 대상 날짜들
     */
    public FriendStatus calculate(LocalDate today, Map<LocalDate, Boolean> drinkByDate, Set<LocalDate> sentDates) {
        LocalDate yesterday = today.minusDays(1);

        // 대표 기록: 오늘 기록이 있으면 오늘, 없으면 어제. 둘 다 없으면 대표 기록 없음.
        LocalDate representativeDate;
        if (drinkByDate.containsKey(today)) {
            representativeDate = today;
        } else if (drinkByDate.containsKey(yesterday)) {
            representativeDate = yesterday;
        } else {
            return new FriendStatus(FriendDrinkStatus.NONE, FriendCheerState.DISABLED, null);
        }

        boolean drank = Boolean.TRUE.equals(drinkByDate.get(representativeDate));
        boolean isToday = representativeDate.equals(today);

        FriendDrinkStatus drinkStatus;
        if (isToday) {
            drinkStatus = drank ? FriendDrinkStatus.DRANK_TODAY : FriendDrinkStatus.NOT_DRANK;
        } else {
            drinkStatus = drank ? FriendDrinkStatus.DRANK_YESTERDAY : FriendDrinkStatus.NOT_DRANK_YESTERDAY;
        }

        // 마시지 않은 기록에는 응원하지 않는다.
        // (어제 마셨어도 오늘 미음주 기록이 생기면 대표 기록이 오늘로 바뀌어 어제 기록에는 응원할 수 없다)
        if (!drank) {
            return new FriendStatus(drinkStatus, FriendCheerState.DISABLED, null);
        }
        if (sentDates.contains(representativeDate)) {
            return new FriendStatus(drinkStatus, FriendCheerState.SENT, null);
        }
        return new FriendStatus(drinkStatus, FriendCheerState.ACTIVE, representativeDate);
    }

    public record FriendStatus(FriendDrinkStatus drinkStatus, FriendCheerState cheerState, LocalDate cheerTargetDate) {
    }
}
