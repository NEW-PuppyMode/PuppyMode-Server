package com.umc.puppymode2.domain.notification.dto;

public record DrinkReminderTarget(String fcmToken, String username, Long userId) {
}
