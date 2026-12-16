package com.umc.puppymode2.domain.goal.service;

import com.umc.puppymode2.domain.goal.converter.UserGoalHistoryConverter;
import com.umc.puppymode2.domain.goal.dto.GoalPostRequestDTO;
import com.umc.puppymode2.domain.goal.dto.GoalPostResponseDTO;
import com.umc.puppymode2.domain.goal.entity.UserGoalHistory;
import com.umc.puppymode2.domain.goal.repository.UserGoalHistoryRepository;
import com.umc.puppymode2.global.cache.DrinkReportCacheService;
import com.umc.puppymode2.global.util.TimeConstants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class UserGoalHistoryCommandServiceImpl implements UserGoalHistoryCommandService {

    private final UserGoalHistoryRepository repository;
    private final UserGoalHistoryConverter converter;
    private final DrinkReportCacheService reportCacheService;

    @Transactional
    @Override
    public GoalPostResponseDTO postGoal(Long userId, GoalPostRequestDTO dto) {

        LocalDate now = LocalDate.now(TimeConstants.KST);
        LocalDate goalMonth = now.withDayOfMonth(1);
        LocalDateTime goalSetAt = LocalDateTime.now(TimeConstants.KST);
        int maxGoal = now.lengthOfMonth();

        try {

            // 새로운 목표 설정
            if (Boolean.TRUE.equals(dto.getIsNew())) {

                if (dto.getGoal() == null) {
                    throw new IllegalArgumentException("새로운 목표 설정 시 goal 값은 필수입니다.");
                }

                // 0은 "한 번도 마시지 않기" 목표로 허용한다 (#242)
                if (dto.getGoal() < 0 || dto.getGoal() > maxGoal) {
                    throw new IllegalArgumentException("목표는 0 이상 " + maxGoal + " 이하여야 합니다.");
                }

                if (repository.existsByUserIdAndGoalMonth(userId, goalMonth)) {
                    throw new IllegalStateException("이미 이번 달 목표가 설정되어 있습니다.");
                }

                UserGoalHistory newGoal = converter.toEntity(dto, userId, goalMonth, goalSetAt);

                repository.saveAndFlush(newGoal);

                // 이번 달 목표(goal)가 방금 바뀌었으므로, 캐시된 이번 달 리포트도 무효화
                reportCacheService.evict(userId, YearMonth.from(goalMonth));

                return GoalPostResponseDTO.builder()
                        .isSuccess(true)
                        .code("POST_GOAL_SUCCESS")
                        .message("목표 설정 성공")
                        .build();
            }

            // 기존 목표 유지
            UserGoalHistory lastGoal = repository.findTopByUserIdOrderByGoalMonthDesc(userId)
                    .orElseThrow(() -> new IllegalArgumentException("기존 목표가 없습니다."));

            if (repository.existsByUserIdAndGoalMonth(userId, goalMonth)) {
                throw new IllegalStateException("이미 이번 달 목표가 설정되어 있습니다.");
            }

            int adjustedGoal = Math.min(lastGoal.getMonthlyGoalCount(), maxGoal);

            UserGoalHistory copiedGoal = UserGoalHistory.builder()
                    .userId(userId)
                    .goalMonth(goalMonth)
                    .monthlyGoalCount(adjustedGoal)
                    .goalSetAt(goalSetAt)
                    .build();

            repository.saveAndFlush(copiedGoal);

            // 기존 목표를 그대로 이어받았더라도 이번 달 목표 row가 새로 생긴 것이므로 동일하게 무효화
            reportCacheService.evict(userId, YearMonth.from(goalMonth));

            return GoalPostResponseDTO.builder()
                    .isSuccess(true)
                    .code("MAINTAIN_GOAL_SUCCESS")
                    .message("기존 목표 유지 성공")
                    .build();

        } catch (DataIntegrityViolationException e) {

            // DB UNIQUE(user_id, goal_month) 제약 위반
            Throwable cause = e;

            while (cause != null) {
                if (cause instanceof ConstraintViolationException constraintException) {
                    if ("uk_user_goal_month".equals(constraintException.getConstraintName())) {
                        throw new IllegalStateException("이미 이번 달 목표가 설정되어 있습니다.");
                    }
                }
                cause = cause.getCause();
            }

            throw e;
        }
    }
}