package com.umc.puppymode2.domain.notification.controller;

import com.umc.puppymode2.domain.notification.dto.NotificationSettingRequestDTO;
import com.umc.puppymode2.domain.notification.dto.NotificationSettingResponseDTO;
import com.umc.puppymode2.domain.notification.service.NotificationSettingService;
import com.umc.puppymode2.global.apiPayload.ApiResponse;
import com.umc.puppymode2.global.apiPayload.code.status.SuccessStatus;
import com.umc.puppymode2.global.auth.context.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name="notification-setting-controller", description = "알림 수신 여부 설정 API")
@RestController
@RequestMapping("/notification-settings")
@RequiredArgsConstructor
public class NotificationSettingController {

    private final UserContext userContext;
    private final NotificationSettingService notificationSettingService;

    @Operation(summary = "알림 수신 여부 조회", description = """
            현재 유저의 알림 수신 여부를 조회합니다.

            - `receiveNotifications`: 음주 기록 알림 수신 여부
            - `receiveFriendNotifications`: 친구 알림 수신 여부
            """)
    @GetMapping
    public ResponseEntity<ApiResponse<NotificationSettingResponseDTO>> getStatus(){
        Long userId = userContext.getCurrentUserId();
        NotificationSettingResponseDTO result = notificationSettingService.getStatus(userId);
        return ResponseEntity.ok(ApiResponse.onSuccess(
                result,
                SuccessStatus.NOTIFICATION_STATUS_SUCCESS.getCode(),
                SuccessStatus.NOTIFICATION_STATUS_SUCCESS.getMessage()
                )
        );
    }

    @Operation(summary = "알림 수신 여부 변경", description = """
            알림 수신 여부를 변경합니다. 변경할 필드만 보내면 되며, 두 필드를 모두 생략하면 요청이 실패합니다.

            두 설정은 서로 독립적입니다.
            - `receiveNotifications`: 음주 기록 알림 수신 여부
            - `receiveFriendNotifications`: 친구 알림 수신 여부 (기본값 `true`)

            **친구 알림으로 발송되는 푸시**

            | 상황 | 받는 사람 | 제목 | 본문 | data.landing |
            |---|---|---|---|---|
            | 친구 요청 (재요청 포함) | 요청받은 사람 | 친구 요청이 도착했어요 | {이름}님이 친구가 되고 싶어해요 | `friend_request` |
            | 친구 요청 수락 (서로 요청해 자동 수락된 경우 포함) | 먼저 요청한 사람 | 친구 요청이 수락됐어요 | {이름}님과 친구가 됐어요 | `friend_list` |
            | 응원 수신 | 응원받은 사람 | 응원이 도착했어요 | {이름}님: {응원 문구} | `cheers_received` |

            - 친구 요청 거절 시에는 푸시를 보내지 않습니다.
            - `receiveFriendNotifications`가 `false`면 푸시만 보내지 않으며, 친구 요청과 응원은 그대로 저장되어 앱 안에서 조회됩니다.
            - 푸시를 받으려면 `POST /fcm/tokens`로 기기의 FCM 토큰이 등록되어 있어야 합니다.
            """)
    @PatchMapping
    public ResponseEntity<ApiResponse<NotificationSettingResponseDTO>> update(
            @Valid @RequestBody NotificationSettingRequestDTO request) {
        Long userId = userContext.getCurrentUserId();
        NotificationSettingResponseDTO result = notificationSettingService.update(userId, request);
        return ResponseEntity.ok(ApiResponse.onSuccess(
                result,
                SuccessStatus.NOTIFICATION_UPDATE_SUCCESS.getCode(),
                SuccessStatus.NOTIFICATION_UPDATE_SUCCESS.getMessage()
                )
        );
    }
}
