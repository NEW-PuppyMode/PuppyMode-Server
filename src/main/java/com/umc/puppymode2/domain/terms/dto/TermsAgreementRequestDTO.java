package com.umc.puppymode2.domain.terms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "약관 동의 요청 DTO")
public class TermsAgreementRequestDTO {

    @Schema(description = "만 14세 이상 확인 (필수, true여야 함)", example = "true")
    @NotNull(message = "필수 약관에 모두 동의해주세요")
    private Boolean ageOver14;

    @Schema(description = "서비스 이용약관 동의 (필수, true여야 함)", example = "true")
    @NotNull(message = "필수 약관에 모두 동의해주세요")
    private Boolean serviceTerms;
}
