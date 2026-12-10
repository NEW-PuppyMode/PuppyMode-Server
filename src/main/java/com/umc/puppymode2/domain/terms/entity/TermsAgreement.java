package com.umc.puppymode2.domain.terms.entity;

import com.umc.puppymode2.domain.common.BaseEntity;
import com.umc.puppymode2.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 약관 동의 이력
 *
 * 약관 버전마다 한 번씩 행이 쌓임 - 누가 언제 어느 버전에 동의했는지 기록 목적
 */
@Entity
@Table(
        name = "user_terms_agreement",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_terms_version",
                        columnNames = {"user_id", "terms_version"})
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TermsAgreement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "terms_agreement_id")
    private Long termsAgreementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 동의한 약관 버전 (TermsPolicy.CURRENT_VERSION)
    @Column(name = "terms_version", nullable = false, length = 20)
    private String termsVersion;

    // 만 14세 이상 확인
    @Column(name = "age_over_14", nullable = false)
    private boolean ageOver14;

    // 서비스 이용약관 동의
    @Column(name = "service_terms", nullable = false)
    private boolean serviceTerms;

    // 동의 시각
    @Column(name = "agreed_at", nullable = false)
    private LocalDateTime agreedAt;

    public static TermsAgreement of(User user, String termsVersion) {
        TermsAgreement agreement = new TermsAgreement();
        agreement.user = user;
        agreement.termsVersion = termsVersion;
        agreement.ageOver14 = true;
        agreement.serviceTerms = true;
        agreement.agreedAt = LocalDateTime.now();
        return agreement;
    }

}
