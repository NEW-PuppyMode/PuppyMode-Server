package com.umc.puppymode2.domain.notification.event;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// 앱과 약속한 값이므로 문자열을 그대로 적어 검증한다.
class SocialPushTypeTest {

    @Test
    void 친구_요청은_친구_목록으로_이동한다() {
        assertThat(SocialPushType.FRIEND_REQUEST.toData(123L)).isEqualTo(
                Map.of("landing", "friend_list", "type", "friend_request", "senderId", "123"));
    }

    @Test
    void 친구_요청_수락은_친구_목록으로_이동한다() {
        assertThat(SocialPushType.FRIEND_ACCEPTED.toData(123L)).isEqualTo(
                Map.of("landing", "friend_list", "type", "friend_accepted", "senderId", "123"));
    }

    @Test
    void 응원은_받은_응원으로_이동한다() {
        assertThat(SocialPushType.CHEER.toData(123L)).isEqualTo(
                Map.of("landing", "cheers_received", "type", "cheer", "senderId", "123"));
    }
}
