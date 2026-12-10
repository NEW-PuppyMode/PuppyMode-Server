package com.umc.puppymode2.domain.cheer.event;

import com.umc.puppymode2.domain.cheer.entity.enums.CheerCategory;

// category는 푸시 문구를 분류(응원/위로/장난)별로 고르는 데 쓴다.
public record CheerReceivedEvent(Long receiverId, Long senderId, CheerCategory category, String message) {
}
