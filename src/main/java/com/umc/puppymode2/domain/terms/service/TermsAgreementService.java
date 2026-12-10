package com.umc.puppymode2.domain.terms.service;

import com.umc.puppymode2.domain.terms.dto.TermsAgreementRequestDTO;

public interface TermsAgreementService {

    void agree(Long userId, TermsAgreementRequestDTO request);
}
