package com.umc.puppymode2.domain.terms.repository;

import com.umc.puppymode2.domain.terms.entity.TermsAgreement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TermsAgreementRepository extends JpaRepository<TermsAgreement, Long> {

    boolean existsByUser_UserIdAndTermsVersion(Long userId, String termsVersion);
}
