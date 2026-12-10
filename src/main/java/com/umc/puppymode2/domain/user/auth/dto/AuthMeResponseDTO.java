package com.umc.puppymode2.domain.user.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "현재 사용자 상태 조회 응답 DTO")
public record AuthMeResponseDTO(

        @Schema(
                description = "사용자 고유 ID (분석 도구 식별용, 문자열)",
                example = "12345"
        )
        String userId,

        @Schema(
                description = "온보딩 완료 여부 (deprecated + 신규 개발 시에는 isPuppyTestCompledted)",
                example = "true"
        )
        boolean isOnboarded,

        @Schema(
                description = "강아지 유형 검사 완료 여부 (isOnboarded와 동일한 값)",
                example = "true"
        )
        boolean isPuppyTestCompleted,

        @Schema(
                description = "온보딩(강아지 이름/내 이름/목표 설정) 완료 여부",
                example = "false"
        )
        boolean onboardingCompleted,

        @Schema(
                description = "튜토리얼 진행 여부",
                example = "false"
        )
        boolean tutorialShown,

        @Schema(
                description = "현재 버전 약관 동의 여부 (false면 신규 가입 동의 화면 또는 기존 회원 약관 팝업 노출)",
                example = "false"
        )
        boolean termsAgreed
) {
}