package com.umc.puppymode2.domain.terms;

/**
 * 약관 버전 정책
 *
 * 약관 본문은 프론트에서 관리. 서버는 현재 버전에 동의했는지만 기록함
 * 약관 개정 시 이 값만 바꾸면 됨. 그러면 모든 유저의 /auth/me termsAgreed가 false가 되어
 * 앱에서 기존 회원 팝업을 다시 띄운다. 앱에 포함된 약관 본문의 버전과 같아야 함.
 */
public final class TermsPolicy {

    public static final String CURRENT_VERSION = "2026-12-01";
    private TermsPolicy() {
    }
}
