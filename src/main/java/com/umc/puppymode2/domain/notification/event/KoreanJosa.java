package com.umc.puppymode2.domain.notification.event;

// 이름 뒤에 붙는 조사를 받침 여부에 맞게 고른다.
final class KoreanJosa {

    private static final char HANGUL_BASE = '가';
    private static final char HANGUL_LAST = '힣';
    private static final int JONGSEONG_COUNT = 28;

    private KoreanJosa() {
    }

    /**
     * 주격 조사 "이가" / "가".
     * 받침이 있으면 "이가"(예: 초롱이 → 초롱이가, 몽실 → 몽실이가), 없으면 "가"(예: 쿠키 → 쿠키가).
     * 마지막 글자가 한글이 아니면(영문·숫자 등) 받침을 알 수 없으므로 "(이)가"를 쓴다.
     */
    static String iGa(String word) {
        char last = word.charAt(word.length() - 1);
        if (last < HANGUL_BASE || last > HANGUL_LAST) {
            return "(이)가";
        }
        boolean hasJongseong = (last - HANGUL_BASE) % JONGSEONG_COUNT != 0;
        return hasJongseong ? "이가" : "가";
    }
}
