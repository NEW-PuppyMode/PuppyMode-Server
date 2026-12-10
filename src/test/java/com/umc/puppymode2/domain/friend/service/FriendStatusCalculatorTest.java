package com.umc.puppymode2.domain.friend.service;

import com.umc.puppymode2.domain.friend.dto.FriendCheerState;
import com.umc.puppymode2.domain.friend.dto.FriendDrinkStatus;
import com.umc.puppymode2.domain.friend.service.FriendStatusCalculator.FriendStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FriendStatusCalculatorTest {

    private final FriendStatusCalculator calculator = new FriendStatusCalculator();

    private final LocalDate today = LocalDate.of(2026, 9, 21);
    private final LocalDate yesterday = today.minusDays(1);

    // ---------------------------------------------------------------- 정책 표: 오늘 기록 있음 (어제 기록 상관없음)

    @Test
    void 오늘_마셨으면_오늘_한_잔_했어요이고_오늘_기록_기준으로_ACTIVE() {
        FriendStatus status = calculator.calculate(today, Map.of(today, true), Set.of());

        assertEquals(FriendDrinkStatus.DRANK_TODAY, status.drinkStatus());
        assertEquals(FriendCheerState.ACTIVE, status.cheerState());
        assertEquals(today, status.cheerTargetDate());
    }

    @Test
    void 오늘_마셨고_오늘_기록에_응원했으면_SENT() {
        FriendStatus status = calculator.calculate(today, Map.of(today, true), Set.of(today));

        assertEquals(FriendDrinkStatus.DRANK_TODAY, status.drinkStatus());
        assertEquals(FriendCheerState.SENT, status.cheerState());
        assertNull(status.cheerTargetDate());
    }

    @Test
    void 이틀_연속_마셨으면_어제가_아니라_오늘_기록이_응원_대상이다() {
        FriendStatus status = calculator.calculate(today, Map.of(yesterday, true, today, true), Set.of());

        assertEquals(FriendDrinkStatus.DRANK_TODAY, status.drinkStatus());
        assertEquals(FriendCheerState.ACTIVE, status.cheerState());
        assertEquals(today, status.cheerTargetDate());
    }

    @Test
    void 오늘_마셨고_어제_안_마셨어도_오늘_기록_기준이다() {
        FriendStatus status = calculator.calculate(today, Map.of(yesterday, false, today, true), Set.of());

        assertEquals(FriendDrinkStatus.DRANK_TODAY, status.drinkStatus());
        assertEquals(FriendCheerState.ACTIVE, status.cheerState());
        assertEquals(today, status.cheerTargetDate());
    }

    @Test
    void 오늘_안_마셨으면_오늘은_술을_안_마셨어요이고_버튼_없음() {
        FriendStatus status = calculator.calculate(today, Map.of(today, false), Set.of());

        assertEquals(FriendDrinkStatus.NOT_DRANK, status.drinkStatus());
        assertEquals(FriendCheerState.DISABLED, status.cheerState());
        assertNull(status.cheerTargetDate());
    }

    // ---------------------------------------------------------------- 정책 표: 오늘 기록 없음

    @Test
    void 오늘_기록_없이_어제_마셨으면_어제_한_잔_했어요이고_어제_기록_기준으로_ACTIVE() {
        FriendStatus status = calculator.calculate(today, Map.of(yesterday, true), Set.of());

        assertEquals(FriendDrinkStatus.DRANK_YESTERDAY, status.drinkStatus());
        assertEquals(FriendCheerState.ACTIVE, status.cheerState());
        assertEquals(yesterday, status.cheerTargetDate());
    }

    @Test
    void 오늘_기록_없이_어제_마셨고_어제_기록에_응원했으면_SENT() {
        FriendStatus status = calculator.calculate(today, Map.of(yesterday, true), Set.of(yesterday));

        assertEquals(FriendDrinkStatus.DRANK_YESTERDAY, status.drinkStatus());
        assertEquals(FriendCheerState.SENT, status.cheerState());
        assertNull(status.cheerTargetDate());
    }

    @Test
    void 오늘_기록_없이_어제_안_마셨으면_어제는_술을_안_마셨어요이고_버튼_없음() {
        FriendStatus status = calculator.calculate(today, Map.of(yesterday, false), Set.of());

        assertEquals(FriendDrinkStatus.NOT_DRANK_YESTERDAY, status.drinkStatus());
        assertEquals(FriendCheerState.DISABLED, status.cheerState());
        assertNull(status.cheerTargetDate());
    }

    @Test
    void 어제_오늘_기록이_모두_없으면_최근_기록이_없어요이고_버튼_없음() {
        FriendStatus status = calculator.calculate(today, Map.of(), Set.of());

        assertEquals(FriendDrinkStatus.NONE, status.drinkStatus());
        assertEquals(FriendCheerState.DISABLED, status.cheerState());
        assertNull(status.cheerTargetDate());
    }

    // ---------------------------------------------------------------- 예외 케이스

    @Test
    void 예외1_어제_기록에_응원한_뒤_친구가_오늘_마시면_오늘_기록에_다시_응원할_수_있다() {
        FriendStatus status = calculator.calculate(
                today, Map.of(yesterday, true, today, true), Set.of(yesterday));

        assertEquals(FriendDrinkStatus.DRANK_TODAY, status.drinkStatus());
        assertEquals(FriendCheerState.ACTIVE, status.cheerState());
        assertEquals(today, status.cheerTargetDate());
    }

    @Test
    void 예외2_어제_마시고_오늘_미음주_기록을_남기면_어제_기록에도_응원할_수_없다() {
        FriendStatus status = calculator.calculate(today, Map.of(yesterday, true, today, false), Set.of());

        assertEquals(FriendDrinkStatus.NOT_DRANK, status.drinkStatus());
        assertEquals(FriendCheerState.DISABLED, status.cheerState());
        assertNull(status.cheerTargetDate());
    }

    // ---------------------------------------------------------------- 자정 경계

    @Test
    void 자정이_지나_날짜가_바뀌면_오늘_기록이_어제_기록이_되고_이틀이_지나면_사라진다() {
        // 9/21 음주 기록 하나만 있는 친구를 기준으로 날짜만 바꿔가며 본다.
        //  - 9/21 : 오늘 음주 → 오늘 기록 기준 응원 가능
        //  - 9/22 : 자정이 지나 그 기록이 "어제"가 됨, 오늘 기록 없음 → 어제 기록 기준 응원 가능
        //  - 9/23 : 이틀이 지나 어제/오늘 어디에도 해당 없음 → 최근 기록 없음
        Map<LocalDate, Boolean> records = Map.of(today, true);

        FriendStatus before = calculator.calculate(today, records, Set.of());
        FriendStatus afterMidnight = calculator.calculate(today.plusDays(1), records, Set.of());
        FriendStatus twoDaysLater = calculator.calculate(today.plusDays(2), records, Set.of());

        assertEquals(today, before.cheerTargetDate());
        assertEquals(FriendDrinkStatus.DRANK_YESTERDAY, afterMidnight.drinkStatus());
        assertEquals(today, afterMidnight.cheerTargetDate());
        assertEquals(FriendDrinkStatus.NONE, twoDaysLater.drinkStatus());
        assertEquals(FriendCheerState.DISABLED, twoDaysLater.cheerState());
    }
}
