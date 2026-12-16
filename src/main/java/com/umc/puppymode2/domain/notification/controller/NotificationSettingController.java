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

            | 상황 | 받는 사람 | 제목 | 본문 | data.landing | data.type |
            |---|---|---|---|---|---|
            | 친구 요청 (재요청 포함) ① | 요청받은 사람 | {닉네임}님이 친구 신청을 보냈어요! | 눌러서 확인해보세요 | `friend_list` | `friend_request` |
            | 친구 요청 ② | 요청받은 사람 | {강아지}(이)가 친구 신청을 보냈어요! | {닉네임}님 멍뭉이에요. 친구가 되어 줄래요? | `friend_list` | `friend_request` |
            | 친구 요청 ③ | 요청받은 사람 | {닉네임}님의 {강아지}(이)가 인사해요 | 친구가 되면 같이 약속을 지켜볼 수 있어요 | `friend_list` | `friend_request` |
            | 친구 요청 수락 (서로 요청해 자동 수락된 경우 포함) | 먼저 요청한 사람 | {내 강아지}에게 새 친구가 생겼어요 | {닉네임}님이 친구 신청을 수락했어요 | `friend_list` | `friend_accepted` |
            | 응원 수신 (응원) | 응원받은 사람 | ♥️ {닉네임}님이 응원을 보냈어요 | {응원 문구} | `cheers_received` | `cheer` |
            | 응원 수신 (위로) | 응원받은 사람 | ♥️ {닉네임}님이 위로를 건넸어요 | {응원 문구} | `cheers_received` | `cheer` |
            | 응원 수신 (장난) | 응원받은 사람 | ♥️ {닉네임}님이 한마디 남겼어요 | 뭐라고 했는지 확인해 보세요 | `cheers_received` | `cheer` |

            - `data.landing`은 이동할 화면, `data.type`은 알림 종류입니다.
            - 모든 친구 알림의 `data.senderId`에는 알림을 일으킨 사람(요청·수락·응원한 사람)의 userId가 문자열로 담깁니다. 예: `"123"`
            - 친구 요청 푸시는 ①②③ 중 하나를 무작위로 보냅니다. 요청한 사람에게 강아지가 없으면 ①로 보냅니다.
            - 친구 요청 수락 푸시의 강아지는 푸시를 받는 사람 본인의 강아지입니다. 강아지가 없으면 제목은 "새 친구가 생겼어요"입니다.
            - 강아지 이름 뒤 조사는 받침에 따라 "이가" / "가"로 붙습니다.
            - 장난 응원은 푸시에 문구를 보여주지 않습니다.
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
