package com.umc.puppymode2.domain.terms.repository;

import com.umc.puppymode2.domain.terms.TermsPolicy;
import com.umc.puppymode2.domain.terms.entity.TermsAgreement;
import com.umc.puppymode2.domain.user.auth.enums.Provider;
import com.umc.puppymode2.domain.user.entity.User;
import com.umc.puppymode2.domain.user.entity.enums.UserStatus;
import com.umc.puppymode2.domain.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TermsAgreementCascadeTest {

    @Autowired private UserRepository userRepository;
    @Autowired private TermsAgreementRepository termsAgreementRepository;
    @Autowired private TestEntityManager em;

    @Test
    @DisplayName("유저를 삭제하면 약관 동의 이력도 함께 삭제된다")
    void 유저_삭제시_약관_동의_이력도_삭제() {
        // given: 유저 + 약관 동의 이력 저장
        User user = User.builder()
                .username("테스트")
                .email("terms-test@test.com")
                .provider(Provider.KAKAO)
                .status(UserStatus.NORMAL)
                .build();
        em.persist(user);
        em.persist(TermsAgreement.of(user, TermsPolicy.CURRENT_VERSION));
        em.flush();
        em.clear();

        // when: 탈퇴 마지막 단계와 같은 방식으로 유저 삭제
        User found = userRepository.findById(user.getUserId()).orElseThrow();
        userRepository.delete(found);
        em.flush();

        // then
        assertEquals(0, termsAgreementRepository.count());
    }
}
