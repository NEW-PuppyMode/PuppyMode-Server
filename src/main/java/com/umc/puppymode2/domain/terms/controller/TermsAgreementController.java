package com.umc.puppymode2.domain.terms.controller;

import com.umc.puppymode2.domain.terms.dto.TermsAgreementRequestDTO;
import com.umc.puppymode2.domain.terms.service.TermsAgreementService;
import com.umc.puppymode2.global.apiPayload.ApiResponse;
import com.umc.puppymode2.global.apiPayload.code.status.ErrorStatus;
import com.umc.puppymode2.global.apiPayload.code.status.SuccessStatus;
import com.umc.puppymode2.global.auth.context.UserContext;
import com.umc.puppymode2.global.config.swagger.ApiErrorCodeExamples;
import com.umc.puppymode2.global.config.swagger.ApiSuccessResponseExample;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/terms")
@Tag(name = "Terms", description = "약관 동의 API")
public class TermsAgreementController {

    private final TermsAgreementService termsAgreementService;
    private final UserContext userContext;

    /**
     * 약관 동의 등록
     *
     * 신규 가입 동의 화면 또는 기존 회원 약관 팝업에서 "계속하기"를 누를 때 호출
     * 현재 버전 약관 동의 이력이 저장되고,
     * 다음 GET /auth/me 조회 시 termsAgreed가 true로 동의 화면이 다시 노출되지 않음.
     */
    @Operation(
            summary = "약관 동의 등록",
            description = """
                    현재 버전 약관(만 14세 이상, 서비스 이용약관)에 동의.
                    
                    - 호출 시점: 약관 동의 화면/팝업에서 "계속하기" 누를 때
                    - ageOver14, serviceTerms 모두 true여야 하며, 하나라도 false면 400 응답
                    - 멱등성: 이미 현재 버전에 동의한 상태에서 재호출해도 200 응답
                    """
    )
    @PostMapping("/agreement")
    @ApiSuccessResponseExample(
            status = SuccessStatus.TERMS_AGREE_SUCCESS,
            responseType = Void.class
    )
    @ApiErrorCodeExamples({
            ErrorStatus.REQUIRED_TERMS_NOT_AGREED,
            ErrorStatus.AUTH_INVALID_TOKEN,
            ErrorStatus.USER_NOT_FOUND
    })
    public ResponseEntity<ApiResponse<Void>> agree(@Valid @RequestBody TermsAgreementRequestDTO request) {
        Long userId = userContext.getCurrentUserId();
        termsAgreementService.agree(userId, request);

        return ResponseEntity.ok(ApiResponse.onSuccess(
                null,
                SuccessStatus.TERMS_AGREE_SUCCESS.getCode(),
                SuccessStatus.TERMS_AGREE_SUCCESS.getMessage()
        ));
    }
}
