package com.umc.puppymode2.domain.friend.dto;

// 친구 목록의 「응원하기」 버튼 상태. 대표 기록(오늘 기록이 있으면 오늘, 없으면 어제) 기준이다.
public enum FriendCheerState {
    ACTIVE,   // 응원하기: 대표 기록이 음주이고 그 날짜에 아직 응원을 안 보냄
    SENT,     // 응원 보냄: 대표 기록이 음주이고 그 날짜에 이미 응원을 보냄
    DISABLED  // 버튼 없음: 대표 기록이 미음주이거나 어제·오늘 기록이 없음
}
