package com.umc.puppymode2.domain.friend.dto;

// 친구 목록의 음주 문구 표시용 상태.
// 대표 기록(오늘 기록이 있으면 오늘, 없으면 어제) 하나만 기준으로 정한다.
public enum FriendDrinkStatus {
    DRANK_TODAY,         // 오늘 한 잔 했어요       (오늘 is_drink = true)
    NOT_DRANK,           // 오늘은 술을 안 마셨어요  (오늘 기록이 있고 is_drink = false)
    DRANK_YESTERDAY,     // 어제 한 잔 했어요       (오늘 기록 없음, 어제 is_drink = true)
    NOT_DRANK_YESTERDAY, // 어제는 술을 안 마셨어요  (오늘 기록 없음, 어제 기록이 있고 is_drink = false)
    NONE                 // 최근 기록이 없어요       (어제·오늘 모두 기록 없음)
}
