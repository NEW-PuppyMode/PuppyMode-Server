package com.umc.puppymode2.domain.notification.event;

import com.umc.puppymode2.domain.cheer.entity.enums.CheerCategory;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.random.RandomGenerator;

/**
 * 소셜 푸시(친구 요청·친구 요청 수락·응원) 문구를 만든다. (#238 기획 확정안)
 *
 * DB나 FCM에 의존하지 않는 순수 계산이라, 강아지 유무·응원 분류·랜덤 선택을 단위 테스트할 수 있다.
 *
 * | 상황      | 제목                                        | 본문                                          |
 * |-----------|---------------------------------------------|-----------------------------------------------|
 * | 친구 요청 | 아래 3개 중 랜덤                             |                                               |
 * |  ①        | {닉네임}님이 친구 신청을 보냈어요!             | 눌러서 확인해보세요                             |
 * |  ②        | {강아지}이가/가 친구 신청을 보냈어요!          | {닉네임}님 멍뭉이에요. 친구가 되어 줄래요?       |
 * |  ③        | {닉네임}님의 {강아지}이가/가 인사해요          | 친구가 되면 같이 약속을 지켜볼 수 있어요         |
 * | 수락      | {내 강아지}에게 새 친구가 생겼어요             | {닉네임}님이 친구 신청을 수락했어요             |
 * | 응원      | ♥️ {닉네임}님이 응원을 보냈어요                | {메시지}                                      |
 * | 위로      | ♥️ {닉네임}님이 위로를 건넸어요                | {메시지}                                      |
 * | 장난      | ♥️ {닉네임}님이 한마디 남겼어요                | 뭐라고 했는지 확인해 보세요 (메시지 미노출)      |
 *
 * 강아지가 없는 사용자(온보딩 미완료 등)는 강아지 이름이 들어가지 않는 문구로 대체한다.
 *  - 친구 요청: ① 문구로 고정
 *  - 수락: 제목을 "새 친구가 생겼어요"로
 */
@Component
public class SocialPushMessageFactory {

    private static final int FRIEND_REQUEST_VARIANTS = 3;

    private final RandomGenerator random;

    public SocialPushMessageFactory() {
        this(new Random());
    }

    // 테스트에서 랜덤 선택을 고정하기 위한 생성자
    SocialPushMessageFactory(RandomGenerator random) {
        this.random = random;
    }

    /**
     * @param requesterName      친구 요청을 보낸 사람의 닉네임
     * @param requesterPuppyName 친구 요청을 보낸 사람의 강아지 이름. 강아지가 없으면 null
     */
    public SocialPushMessage friendRequest(String requesterName, String requesterPuppyName) {
        if (isBlank(requesterPuppyName)) {
            return friendRequestByName(requesterName);
        }
        return switch (random.nextInt(FRIEND_REQUEST_VARIANTS)) {
            case 0 -> friendRequestByName(requesterName);
            case 1 -> new SocialPushMessage(
                    requesterPuppyName + KoreanJosa.iGa(requesterPuppyName) + " 친구 신청을 보냈어요!",
                    requesterName + "님 멍뭉이에요. 친구가 되어 줄래요?");
            default -> new SocialPushMessage(
                    requesterName + "님의 " + requesterPuppyName + KoreanJosa.iGa(requesterPuppyName) + " 인사해요",
                    "친구가 되면 같이 약속을 지켜볼 수 있어요");
        };
    }

    /**
     * @param accepterName      친구 요청을 수락한 사람의 닉네임
     * @param receiverPuppyName 푸시를 받는 사람(먼저 요청한 사람) 본인의 강아지 이름. 강아지가 없으면 null
     */
    public SocialPushMessage friendRequestAccepted(String accepterName, String receiverPuppyName) {
        String title = isBlank(receiverPuppyName)
                ? "새 친구가 생겼어요"
                : receiverPuppyName + "에게 새 친구가 생겼어요";
        return new SocialPushMessage(title, accepterName + "님이 친구 신청을 수락했어요");
    }

    /**
     * @param senderName 응원을 보낸 사람의 닉네임
     * @param category   응원 문구 분류
     * @param message    응원 문구
     */
    public SocialPushMessage cheer(String senderName, CheerCategory category, String message) {
        return switch (category) {
            case CHEER -> new SocialPushMessage("♥️ " + senderName + "님이 응원을 보냈어요", message);
            case COMFORT -> new SocialPushMessage("♥️ " + senderName + "님이 위로를 건넸어요", message);
            // 장난 문구는 푸시에 노출하지 않고 앱에서 확인하게 한다.
            case PRANK -> new SocialPushMessage("♥️ " + senderName + "님이 한마디 남겼어요", "뭐라고 했는지 확인해 보세요");
        };
    }

    private SocialPushMessage friendRequestByName(String requesterName) {
        return new SocialPushMessage(requesterName + "님이 친구 신청을 보냈어요!", "눌러서 확인해보세요");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
