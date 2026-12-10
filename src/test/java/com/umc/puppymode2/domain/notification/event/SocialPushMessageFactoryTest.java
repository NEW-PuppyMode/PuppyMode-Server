package com.umc.puppymode2.domain.notification.event;

import com.umc.puppymode2.domain.cheer.entity.enums.CheerCategory;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SocialPushMessageFactoryTest {

    // nextInt(bound)가 항상 정해진 값을 돌려주는 RandomGenerator
    private SocialPushMessageFactory factoryPicking(int variant) {
        RandomGenerator fixed = new RandomGenerator() {
            @Override public long nextLong() { return 0; }
            @Override public int nextInt(int bound) { return variant; }
        };
        return new SocialPushMessageFactory(fixed);
    }

    // ---------------------------------------------------------------- 친구 요청

    @Test
    void 친구_요청_1번_문구는_닉네임으로_보낸다() {
        SocialPushMessage push = factoryPicking(0).friendRequest("쿠키", "초롱");

        assertEquals(new SocialPushMessage("쿠키님이 친구 신청을 보냈어요!", "눌러서 확인해보세요"), push);
    }

    @Test
    void 친구_요청_2번_문구는_강아지_이름으로_보낸다() {
        SocialPushMessage push = factoryPicking(1).friendRequest("쿠키", "초롱");

        assertEquals(new SocialPushMessage(
                "초롱이가 친구 신청을 보냈어요!", "쿠키님 멍뭉이에요. 친구가 되어 줄래요?"), push);
    }

    @Test
    void 친구_요청_3번_문구는_닉네임과_강아지_이름으로_보낸다() {
        SocialPushMessage push = factoryPicking(2).friendRequest("쿠키", "보리");

        assertEquals(new SocialPushMessage(
                "쿠키님의 보리가 인사해요", "친구가 되면 같이 약속을 지켜볼 수 있어요"), push);
    }

    @Test
    void 요청자에게_강아지가_없으면_랜덤과_무관하게_닉네임_문구로_보낸다() {
        for (int variant = 0; variant < 3; variant++) {
            SocialPushMessage push = factoryPicking(variant).friendRequest("쿠키", null);

            assertEquals(new SocialPushMessage("쿠키님이 친구 신청을 보냈어요!", "눌러서 확인해보세요"), push);
        }
    }

    @Test
    void 강아지_이름이_빈_문자열이어도_닉네임_문구로_보낸다() {
        SocialPushMessage push = factoryPicking(1).friendRequest("쿠키", " ");

        assertEquals("쿠키님이 친구 신청을 보냈어요!", push.title());
    }

    @Test
    void 친구_요청_문구는_3개_중에서_무작위로_고른다() {
        SocialPushMessageFactory factory = new SocialPushMessageFactory(new Random(42));
        Set<String> titles = new HashSet<>();

        for (int i = 0; i < 100; i++) {
            titles.add(factory.friendRequest("쿠키", "보리").title());
        }

        assertEquals(Set.of("쿠키님이 친구 신청을 보냈어요!", "보리가 친구 신청을 보냈어요!", "쿠키님의 보리가 인사해요"), titles);
    }

    // ---------------------------------------------------------------- 친구 요청 수락

    @Test
    void 수락_푸시는_받는_사람_본인_강아지_이름과_수락한_사람_닉네임으로_보낸다() {
        SocialPushMessage push = factoryPicking(0).friendRequestAccepted("쿠키", "초롱");

        assertEquals(new SocialPushMessage("초롱에게 새 친구가 생겼어요", "쿠키님이 친구 신청을 수락했어요"), push);
    }

    @Test
    void 받는_사람에게_강아지가_없으면_수락_푸시_제목에서_강아지를_뺀다() {
        SocialPushMessage push = factoryPicking(0).friendRequestAccepted("쿠키", null);

        assertEquals(new SocialPushMessage("새 친구가 생겼어요", "쿠키님이 친구 신청을 수락했어요"), push);
    }

    // ---------------------------------------------------------------- 응원

    @Test
    void 응원_분류는_응원을_보냈어요와_문구를_보낸다() {
        SocialPushMessage push = factoryPicking(0).cheer("쿠키", CheerCategory.CHEER, "다음엔 꼭 참아보자!");

        assertEquals(new SocialPushMessage("♥️ 쿠키님이 응원을 보냈어요", "다음엔 꼭 참아보자!"), push);
    }

    @Test
    void 위로_분류는_위로를_건넸어요와_문구를_보낸다() {
        SocialPushMessage push = factoryPicking(0).cheer("쿠키", CheerCategory.COMFORT, "너무 자책하지마");

        assertEquals(new SocialPushMessage("♥️ 쿠키님이 위로를 건넸어요", "너무 자책하지마"), push);
    }

    @Test
    void 장난_분류는_문구를_노출하지_않는다() {
        SocialPushMessage push = factoryPicking(0).cheer("쿠키", CheerCategory.PRANK, "이정도면 알콜 중독이야");

        assertEquals(new SocialPushMessage("♥️ 쿠키님이 한마디 남겼어요", "뭐라고 했는지 확인해 보세요"), push);
    }

    // ---------------------------------------------------------------- 조사

    @Test
    void 받침이_있으면_이가_없으면_가_한글이_아니면_괄호_이가를_붙인다() {
        assertEquals("이가", KoreanJosa.iGa("초롱"));
        assertEquals("이가", KoreanJosa.iGa("몽실"));
        assertEquals("가", KoreanJosa.iGa("보리"));
        assertEquals("가", KoreanJosa.iGa("쿠키"));
        assertEquals("(이)가", KoreanJosa.iGa("Max"));
        assertEquals("(이)가", KoreanJosa.iGa("뭉치2"));
    }
}
