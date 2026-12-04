package com.umc.puppymode2.domain.notification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class NotificationSettingRequestDTO {

    @Schema(description = "음주 기록 알림 수신 여부. 생략하면 변경하지 않습니다.")
    private Boolean receiveNotifications;

    @Schema(description = "친구 알림(친구 요청·수락, 응원) 푸시 수신 여부. 생략하면 변경하지 않습니다.")
    private Boolean receiveFriendNotifications;
}
