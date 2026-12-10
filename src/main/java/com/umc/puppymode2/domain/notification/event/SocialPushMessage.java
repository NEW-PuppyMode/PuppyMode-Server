package com.umc.puppymode2.domain.notification.event;

// 소셜 푸시 한 건의 제목과 본문
public record SocialPushMessage(String title, String body) {
}
