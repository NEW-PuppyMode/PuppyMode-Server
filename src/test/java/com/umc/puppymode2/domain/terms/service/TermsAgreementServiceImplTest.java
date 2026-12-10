package com.umc.puppymode2.domain.terms.service;

import com.umc.puppymode2.domain.terms.TermsPolicy;
import com.umc.puppymode2.domain.terms.dto.TermsAgreementRequestDTO;
import com.umc.puppymode2.domain.terms.entity.TermsAgreement;
import com.umc.puppymode2.domain.terms.repository.TermsAgreementRepository;
import com.umc.puppymode2.domain.user.entity.User;
import com.umc.puppymode2.domain.user.repository.UserRepository;
import com.umc.puppymode2.global.apiPayload.code.status.ErrorStatus;
import com.umc.puppymode2.global.exception.GeneralException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TermsAgreementServiceImplTest {

    @Mock private TermsAgreementRepository termsAgreementRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private TermsAgreementServiceImpl service;

    private static final Long ME = 10L;

    @Test
    void 필수_항목_모두_동의하면_현재_버전으로_저장한다() {
        User user = mock(User.class);
        when(termsAgreementRepository.existsByUser_UserIdAndTermsVersion(ME, TermsPolicy.CURRENT_VERSION)).thenReturn(false);
        when(userRepository.findById(ME)).thenReturn(Optional.of(user));

        service.agree(ME, new TermsAgreementRequestDTO(true, true));

        ArgumentCaptor<TermsAgreement> captor = ArgumentCaptor.forClass(TermsAgreement.class);
        verify(termsAgreementRepository).save(captor.capture());
        TermsAgreement saved = captor.getValue();
        assertEquals(user, saved.getUser());
        assertEquals(TermsPolicy.CURRENT_VERSION, saved.getTermsVersion());
        assertTrue(saved.isAgeOver14());
        assertTrue(saved.isServiceTerms());
        assertNotNull(saved.getAgreedAt());
    }

    @Test
    void 만_14세_이상에_동의하지_않으면_400이고_저장하지_않는다() {
        GeneralException e = assertThrows(GeneralException.class,
                () -> service.agree(ME, new TermsAgreementRequestDTO(false, true)));

        assertEquals(ErrorStatus.REQUIRED_TERMS_NOT_AGREED, e.getCode());
        verifyNoInteractions(termsAgreementRepository, userRepository);
    }

    @Test
    void 서비스_이용약관에_동의하지_않으면_400이고_저장하지_않는다() {
        GeneralException e = assertThrows(GeneralException.class,
                () -> service.agree(ME, new TermsAgreementRequestDTO(true, false)));

        assertEquals(ErrorStatus.REQUIRED_TERMS_NOT_AGREED, e.getCode());
        verifyNoInteractions(termsAgreementRepository, userRepository);
    }

    @Test
    void 이미_현재_버전에_동의했으면_다시_저장하지_않고_성공한다() {
        when(termsAgreementRepository.existsByUser_UserIdAndTermsVersion(ME, TermsPolicy.CURRENT_VERSION)).thenReturn(true);

        assertDoesNotThrow(() -> service.agree(ME, new TermsAgreementRequestDTO(true, true)));

        verify(termsAgreementRepository, never()).save(any());
        verifyNoInteractions(userRepository);
    }

    @Test
    void 유저가_없으면_USER_NOT_FOUND() {
        when(termsAgreementRepository.existsByUser_UserIdAndTermsVersion(ME, TermsPolicy.CURRENT_VERSION)).thenReturn(false);
        when(userRepository.findById(ME)).thenReturn(Optional.empty());

        GeneralException e = assertThrows(GeneralException.class,
                () -> service.agree(ME, new TermsAgreementRequestDTO(true, true)));

        assertEquals(ErrorStatus.USER_NOT_FOUND, e.getCode());
        verify(termsAgreementRepository, never()).save(any());
    }
}
