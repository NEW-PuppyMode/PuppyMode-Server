package com.umc.puppymode2.domain.notification.event;

import com.umc.puppymode2.domain.cheer.event.CheerReceivedEvent;
import com.umc.puppymode2.domain.friend.event.FriendRequestAcceptedEvent;
import com.umc.puppymode2.domain.friend.event.FriendRequestReceivedEvent;
import com.umc.puppymode2.domain.notification.entity.FcmToken;
import com.umc.puppymode2.domain.notification.repository.FcmTokenRepository;
import com.umc.puppymode2.domain.notification.service.FcmSender;
import com.umc.puppymode2.domain.puppy.entity.Puppy;
import com.umc.puppymode2.domain.puppy.repository.PuppyRepository;
import com.umc.puppymode2.domain.user.entity.User;
import com.umc.puppymode2.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class SocialNotificationEventListener {

    private static final String DEFAULT_NAME = "친구";

    private final UserRepository userRepository;
    private final PuppyRepository puppyRepository;
    private final FcmTokenRepository fcmTokenRepository;
    private final FcmSender fcmSender;
    private final SocialPushMessageFactory messageFactory;

    // 문구는 SocialPushMessageFactory 참고 (#238)
    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFriendRequestReceived(FriendRequestReceivedEvent event) {
        notify(event.receiverId(), SocialPushType.FRIEND_REQUEST.toData(event.requesterId()), () -> messageFactory.friendRequest(
                nameOf(event.requesterId()), puppyNameOf(event.requesterId())));
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFriendRequestAccepted(FriendRequestAcceptedEvent event) {
        // 수락 푸시의 강아지는 푸시를 받는 사람(먼저 요청한 사람) 본인의 강아지다.
        notify(event.receiverId(), SocialPushType.FRIEND_ACCEPTED.toData(event.accepterId()), () -> messageFactory.friendRequestAccepted(
                nameOf(event.accepterId()), puppyNameOf(event.receiverId())));
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCheerReceived(CheerReceivedEvent event) {
        notify(event.receiverId(), SocialPushType.CHEER.toData(event.senderId()), () -> messageFactory.cheer(
                nameOf(event.senderId()), event.category(), event.message()));
    }

    // 수신 설정과 토큰을 먼저 확인하고, 보낼 때만 문구에 필요한 이름·강아지를 조회한다.
    private void notify(Long receiverId, Map<String, String> data, Supplier<SocialPushMessage> message) {
        User receiver = userRepository.findById(receiverId).orElse(null);
        if (receiver == null || !receiver.isReceiveFriendNotifications()) {
            return;
        }

        List<String> tokens = fcmTokenRepository.findByUserUserId(receiverId).stream()
                .map(FcmToken::getFcmToken)
                .toList();
        if (tokens.isEmpty()) {
            return;
        }

        SocialPushMessage push = message.get();
        fcmSender.sendToTokens(tokens, push.title(), push.body(), data);
    }

    private String nameOf(Long userId) {
        return userRepository.findById(userId)
                .map(User::getUsername)
                .orElse(DEFAULT_NAME);
    }

    // 강아지가 없으면(온보딩 미완료 등) null. 문구 쪽에서 강아지 없는 문구로 대체한다.
    private String puppyNameOf(Long userId) {
        return puppyRepository.findByUser_UserId(userId)
                .map(Puppy::getPuppyName)
                .orElse(null);
    }
}
