package com.umc.puppymode2.domain.terms.service;

import com.umc.puppymode2.domain.terms.TermsPolicy;
import com.umc.puppymode2.domain.terms.dto.TermsAgreementRequestDTO;
import com.umc.puppymode2.domain.terms.entity.TermsAgreement;
import com.umc.puppymode2.domain.terms.repository.TermsAgreementRepository;
import com.umc.puppymode2.domain.user.entity.User;
import com.umc.puppymode2.domain.user.repository.UserRepository;
import com.umc.puppymode2.global.apiPayload.code.status.ErrorStatus;
import com.umc.puppymode2.global.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TermsAgreementServiceImpl implements TermsAgreementService {

    private final TermsAgreementRepository termsAgreementRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void agree(Long userId, TermsAgreementRequestDTO request) {

        // 1. 필수 약관 동의 여부 확인
        if (!Boolean.TRUE.equals(request.getAgeOver14()) || !Boolean.TRUE.equals(request.getServiceTerms())) {
            throw new GeneralException(ErrorStatus.REQUIRED_TERMS_NOT_AGREED);
        }

        // 2. 이미 동의한 약관인지 확인
        if (termsAgreementRepository.existsByUser_UserIdAndTermsVersion(userId, TermsPolicy.CURRENT_VERSION)) {
            return;
        }

        // 3. 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.USER_NOT_FOUND));

        // 4. 저장
        TermsAgreement agreement = TermsAgreement.of(user, TermsPolicy.CURRENT_VERSION);
        termsAgreementRepository.save(agreement);
    }
}
