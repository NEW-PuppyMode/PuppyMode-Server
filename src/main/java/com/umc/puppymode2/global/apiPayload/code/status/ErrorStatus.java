package com.umc.puppymode2.global.apiPayload.code.status;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import com.umc.puppymode2.global.apiPayload.code.BaseErrorCode;
import com.umc.puppymode2.global.apiPayload.code.ErrorReasonDTO;

@Getter
@AllArgsConstructor
public enum ErrorStatus implements BaseErrorCode {

    // 일반적인 에러
    _INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON500", "서버 에러, 관리자에게 문의 바랍니다."),
    _BAD_REQUEST(HttpStatus.BAD_REQUEST, "COMMON400", "잘못된 요청입니다."),
    _UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "COMMON401", "인증이 필요합니다."),
    _FORBIDDEN(HttpStatus.FORBIDDEN, "COMMON403", "금지된 요청입니다."),

    // Temp 관련 에러
    TEMP_EXCEPTION(HttpStatus.BAD_REQUEST, "TEMP4001", "테스트 에러입니다."),

    // OnboardingTest 에러
    INVALID_QUESTION_ID(HttpStatus.BAD_REQUEST, "ONBOARD4001", "유효하지 않은 질문 ID입니다."),
    DUPLICATE_QUESTION_ID(HttpStatus.BAD_REQUEST, "ONBOARD4002", "질문 번호에 중복이 존재합니다."),
    MISSING_QUESTION_IDS(HttpStatus.BAD_REQUEST, "ONBOARD4003", "모든 질문(1~6번)에 대한 응답이 필요합니다."),
    INVALID_TRAIT_COMBINATION(HttpStatus.INTERNAL_SERVER_ERROR, "ONBOARD5001", "유효하지 않은 성향 조합입니다."),

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER4041", "해당 사용자가 존재하지 않습니다."),
    USER_ALREADY_WITHDRAWN(HttpStatus.BAD_REQUEST, "USER4001", "이미 탈퇴한 사용자입니다."),
    USER_ID_NULL(HttpStatus.BAD_REQUEST, "USER_4002", "userId는 필수입니다."),

    // Goal
    GOAL_REWARD_MONTH_NOT_ENDED(HttpStatus.BAD_REQUEST, "GOAL4001", "아직 끝나지 않은 달은 보상을 받을 수 없습니다."),

    // Terms
    REQUIRED_TERMS_NOT_AGREED(HttpStatus.BAD_REQUEST, "TERMS4001", "필수 약관에 모두 동의해주세요"),

    // Puppy 관련 에러
    PUPPY_LEVEL_NOT_FOUND(HttpStatus.NOT_FOUND, "PUPPY4041", "해당 강아지 레벨 정보가 존재하지 않습니다."),
    PUPPY_NOT_FOUND(HttpStatus.NOT_FOUND, "PUPPY4042", "해당 유저의 강아지 정보가 존재하지 않습니다."),
    LEVEL_NOT_FOUND(HttpStatus.NOT_FOUND, "PUPPY4043", "해당 경험치에 맞는 레벨 정보가 존재하지 않습니다."),
    APPEARANCE_NOT_FOUND(HttpStatus.NOT_FOUND, "PUPPY4044", "해당 강아지 외형 정보가 존재하지 않습니다."),

    // Auth 관련 에러
    AUTH_REFRESH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "AUTH4001", "유효하지 않은 Refresh Token입니다."),
    AUTH_INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH4002", "인증 정보가 유효하지 않습니다."),

    // Kakao 로그인 관련 에러
    KAKAO_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "KAKAO4001", "카카오 인증 정보가 유효하지 않습니다. 다시 로그인해주세요."),
    KAKAO_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "KAKAO4002", "카카오 인증 요청이 많습니다. 잠시 후 다시 시도해주세요."),
    KAKAO_SERVER_ERROR(HttpStatus.BAD_GATEWAY, "KAKAO4003", "카카오 서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요."),
    KAKAO_API_ERROR(HttpStatus.BAD_GATEWAY, "KAKAO4004", "카카오 서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요."),
    KAKAO_TOKEN_REFRESH_FAILED(HttpStatus.UNAUTHORIZED, "KAKAO4005", "카카오 인증 갱신에 실패했습니다. 다시 로그인해주세요."),
    KAKAO_USER_INFO_INVALID(HttpStatus.BAD_REQUEST, "KAKAO4006", "카카오 사용자 정보가 올바르지 않습니다. 카카오 계정 설정을 확인해주세요."),
    KAKAO_FORBIDDEN(HttpStatus.FORBIDDEN, "KAKAO4007", "카카오 권한/설정이 부족합니다. 동의 항목 및 앱 설정을 확인해주세요."),
    KAKAO_BAD_REQUEST(HttpStatus.BAD_REQUEST, "KAKAO4008", "카카오 요청 값이 올바르지 않습니다."),
    KAKAO_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "KAKAO4009", "카카오 서비스 점검 중입니다. 잠시 후 다시 시도해주세요."),
    KAKAO_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "KAKAO4010", "카카오 요청 처리 중 시간이 초과되었습니다. 잠시 후 다시 시도해주세요."),

    // Apple 로그인 관련 에러
    APPLE_AUTH_FAILED(HttpStatus.UNAUTHORIZED, "APPLE4001", "애플 로그인에 실패했습니다. 다시 시도해주세요."),
    APPLE_MISSING_REQUIRED_FIELD(HttpStatus.BAD_REQUEST, "APPLE4002", "필수 입력값이 누락되었습니다."),

    // Redis 관련 에러
    REDIS_CONNECTION_FAILURE(HttpStatus.SERVICE_UNAVAILABLE, "REDIS5031", "Redis 서버에 연결할 수 없습니다. 잠시 후 다시 시도해주세요."),

    // Version 관련 에러
    UNSUPPORTED_OS_TYPE(HttpStatus.BAD_REQUEST, "VERSION4001", "지원하지 않는 OS 타입입니다."),
    INVALID_VERSION_FORMAT(HttpStatus.BAD_REQUEST, "VERSION4002", "올바르지 않은 버전 형식입니다."),

    // NotificationSetting 관련 에러
    NOTIFICATION_SETTING_EMPTY_REQUEST(HttpStatus.BAD_REQUEST, "NOTIFICATION4001", "변경할 알림 설정 값을 최소 1개 이상 보내야 합니다."),
    ;

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;

    @Override
    public ErrorReasonDTO getReason() {
        return ErrorReasonDTO.builder()
                .message(message)
                .code(code)
                .isSuccess(false)
                .build();
    }

    @Override
    public ErrorReasonDTO getReasonHttpStatus() {
        return ErrorReasonDTO.builder()
                .message(message)
                .code(code)
                .isSuccess(false)
                .httpStatus(httpStatus)
                .build();
    }
}
