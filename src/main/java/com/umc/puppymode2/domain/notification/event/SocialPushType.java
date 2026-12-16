package com.umc.puppymode2.domain.notification.event;

import lombok.RequiredArgsConstructor;

import java.util.Map;

/**
 * 소셜 푸시 종류별 FCM data. 앱은 푸시를 눌렀을 때 이 값으로 화면을 옮긴다. (#244)
 *
 * landing은 배포된 앱이 아는 값만 쓴다. 모르는 값이면 앱이 화면을 옮기지 않으므로,
 * 값을 바꾸려면 새 값을 처리하는 앱이 먼저 배포되어야 한다.
 */
@RequiredArgsConstructor
public enum SocialPushType {

    FRIEND_REQUEST("friend_list", "friend_request"),
    FRIEND_ACCEPTED("friend_list", "friend_accepted"),
    CHEER("cheers_received", "cheer");

    private final String landing; // 이동할 화면
    private final String type;    // 알림 종류

    /**
     * @param senderId 알림을 일으킨 사람(요청·수락·응원한 사람). FCM data는 문자열만 허용하므로 문자열로 담는다.
     */
    public Map<String, String> toData(Long senderId) {
        return Map.of(
                "landing", landing,
                "type", type,
                "senderId", String.valueOf(senderId)
        );
    }
}
