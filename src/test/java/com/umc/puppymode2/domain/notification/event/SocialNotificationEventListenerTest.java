package com.umc.puppymode2.domain.notification.event;

import com.umc.puppymode2.domain.cheer.entity.enums.CheerCategory;
import com.umc.puppymode2.domain.cheer.event.CheerReceivedEvent;
import com.umc.puppymode2.domain.friend.event.FriendRequestAcceptedEvent;
import com.umc.puppymode2.domain.friend.event.FriendRequestReceivedEvent;
import com.umc.puppymode2.domain.notification.entity.FcmToken;
import com.umc.puppymode2.domain.notification.repository.FcmTokenRepository;
import com.umc.puppymode2.domain.notification.service.FcmSender;
import com.umc.puppymode2.domain.puppy.entity.Puppy;
import com.umc.puppymode2.domain.puppy.repository.PuppyRepository;
import com.umc.puppymode2.domain.user.auth.enums.Provider;
import com.umc.puppymode2.domain.user.entity.User;
import com.umc.puppymode2.domain.user.entity.enums.UserStatus;
import com.umc.puppymode2.domain.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SocialNotificationEventListenerTest {

    @Mock private UserRepository userRepository;
    @Mock private FcmTokenRepository fcmTokenRepository;
    @Mock private FcmSender fcmSender;
    @Mock private PuppyRepository puppyRepository;
    // 친구 요청 문구는 랜덤이라, 리스너 테스트에서는 항상 1번 문구(닉네임)를 고르도록 고정한다.
    @Spy private SocialPushMessageFactory messageFactory = new SocialPushMessageFactory(new java.util.random.RandomGenerator() {
        @Override public long nextLong() { return 0; }
        @Override public int nextInt(int bound) { return 0; }
    });

    @InjectMocks
    private SocialNotificationEventListener listener;

    private static final Long RECEIVER = 10L;
    private static final Long REQUESTER = 20L;

    private User user(Long userId, String username, boolean receiveFriendNotifications) {
        User user = User.builder()
                .username(username)
                .email(userId + "@test.com")
                .provider(Provider.KAKAO)
                .status(UserStatus.NORMAL)
                .build();
        ReflectionTestUtils.setField(user, "userId", userId);
        ReflectionTestUtils.setField(user, "receiveFriendNotifications", receiveFriendNotifications);
        return user;
    }

    private Puppy puppy(String name) {
        Puppy puppy = mock(Puppy.class);
        when(puppy.getPuppyName()).thenReturn(name);
        return puppy;
    }

    @Test
    void 친구_알림이_꺼져있으면_발송하지_않는다() {
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(user(RECEIVER, "receiver", false)));

        listener.onFriendRequestReceived(new FriendRequestReceivedEvent(RECEIVER, REQUESTER));

        verifyNoInteractions(fcmTokenRepository);
        verifyNoInteractions(fcmSender);
    }

    @Test
    void 수신자가_존재하지_않으면_발송하지_않는다() {
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.empty());

        listener.onFriendRequestReceived(new FriendRequestReceivedEvent(RECEIVER, REQUESTER));

        verifyNoInteractions(fcmTokenRepository);
        verifyNoInteractions(fcmSender);
    }

    @Test
    void 등록된_토큰이_없으면_발송하지_않는다() {
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(user(RECEIVER, "receiver", true)));
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of());

        listener.onFriendRequestReceived(new FriendRequestReceivedEvent(RECEIVER, REQUESTER));

        verifyNoInteractions(fcmSender);
    }

    @Test
    @SuppressWarnings("unchecked")
    void 설정이_켜져있고_토큰이_있으면_요청자_이름을_담아_발송한다() {
        User receiver = user(RECEIVER, "receiver", true);
        User requester = user(REQUESTER, "쿠키", true);
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(receiver));
        when(userRepository.findById(REQUESTER)).thenReturn(Optional.of(requester));
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of(
                new FcmToken(receiver, "token-1"),
                new FcmToken(receiver, "token-2")
        ));

        listener.onFriendRequestReceived(new FriendRequestReceivedEvent(RECEIVER, REQUESTER));

        ArgumentCaptor<List<String>> tokensCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<String> titleCaptor = ArgumentCaptor.forClass(String.class);
        verify(fcmSender).sendToTokens(tokensCaptor.capture(), titleCaptor.capture(), anyString(), anyMap());

        assertEquals(List.of("token-1", "token-2"), tokensCaptor.getValue());
        assertTrue(titleCaptor.getValue().contains("쿠키"));
    }

    @Test
    void 요청자_정보를_찾지_못해도_기본_문구로_발송한다() {
        User receiver = user(RECEIVER, "receiver", true);
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(receiver));
        when(userRepository.findById(REQUESTER)).thenReturn(Optional.empty());
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of(new FcmToken(receiver, "token-1")));

        listener.onFriendRequestReceived(new FriendRequestReceivedEvent(RECEIVER, REQUESTER));

        verify(fcmSender).sendToTokens(eq(List.of("token-1")), anyString(), anyString(), anyMap());
    }

    @Test
    void 친구_요청_수락_시_요청자에게_수락자_이름을_담아_발송한다() {
        User requester = user(RECEIVER, "requester", true);
        User accepter = user(REQUESTER, "쿠키", true);
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(requester));
        when(userRepository.findById(REQUESTER)).thenReturn(Optional.of(accepter));
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of(new FcmToken(requester, "token-1")));

        Puppy myPuppy = puppy("초롱");
        when(puppyRepository.findByUser_UserId(RECEIVER)).thenReturn(Optional.of(myPuppy));

        listener.onFriendRequestAccepted(new FriendRequestAcceptedEvent(RECEIVER, REQUESTER));

        // 강아지는 푸시를 받는 사람(요청자) 본인의 강아지다.
        verify(fcmSender).sendToTokens(
                List.of("token-1"), "초롱에게 새 친구가 생겼어요", "쿠키님이 친구 신청을 수락했어요",
                Map.of("landing", "friend_list", "type", "friend_accepted", "senderId", "20"));
        verify(puppyRepository, never()).findByUser_UserId(REQUESTER);
    }

    @Test
    void 요청자에게_강아지가_없으면_수락_푸시_제목에서_강아지를_뺀다() {
        User requester = user(RECEIVER, "requester", true);
        User accepter = user(REQUESTER, "쿠키", true);
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(requester));
        when(userRepository.findById(REQUESTER)).thenReturn(Optional.of(accepter));
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of(new FcmToken(requester, "token-1")));
        when(puppyRepository.findByUser_UserId(RECEIVER)).thenReturn(Optional.empty());

        listener.onFriendRequestAccepted(new FriendRequestAcceptedEvent(RECEIVER, REQUESTER));

        verify(fcmSender).sendToTokens(
                List.of("token-1"), "새 친구가 생겼어요", "쿠키님이 친구 신청을 수락했어요",
                Map.of("landing", "friend_list", "type", "friend_accepted", "senderId", "20"));
    }

    @Test
    void 친구_요청_푸시에는_요청자의_강아지_이름을_넘긴다() {
        User receiver = user(RECEIVER, "receiver", true);
        User requester = user(REQUESTER, "쿠키", true);
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(receiver));
        when(userRepository.findById(REQUESTER)).thenReturn(Optional.of(requester));
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of(new FcmToken(receiver, "token-1")));
        Puppy requesterPuppy = puppy("보리");
        when(puppyRepository.findByUser_UserId(REQUESTER)).thenReturn(Optional.of(requesterPuppy));

        listener.onFriendRequestReceived(new FriendRequestReceivedEvent(RECEIVER, REQUESTER));

        verify(messageFactory).friendRequest("쿠키", "보리");
        verify(fcmSender).sendToTokens(
                List.of("token-1"), "쿠키님이 친구 신청을 보냈어요!", "눌러서 확인해보세요",
                Map.of("landing", "friend_list", "type", "friend_request", "senderId", "20"));
    }

    @Test
    void 응원을_받으면_발신자_이름을_담아_발송한다() {
        User receiver = user(RECEIVER, "receiver", true);
        User sender = user(REQUESTER, "쿠키", true);
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(receiver));
        when(userRepository.findById(REQUESTER)).thenReturn(Optional.of(sender));
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of(new FcmToken(receiver, "token-1")));

        listener.onCheerReceived(new CheerReceivedEvent(RECEIVER, REQUESTER, CheerCategory.COMFORT, "그래 마실 수도 있지"));

        verify(fcmSender).sendToTokens(
                List.of("token-1"), "♥️ 쿠키님이 위로를 건넸어요", "그래 마실 수도 있지",
                Map.of("landing", "cheers_received", "type", "cheer", "senderId", "20"));
    }

    @Test
    void 장난_응원은_푸시에_문구를_노출하지_않는다() {
        User receiver = user(RECEIVER, "receiver", true);
        User sender = user(REQUESTER, "쿠키", true);
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(receiver));
        when(userRepository.findById(REQUESTER)).thenReturn(Optional.of(sender));
        when(fcmTokenRepository.findByUserUserId(RECEIVER)).thenReturn(List.of(new FcmToken(receiver, "token-1")));

        listener.onCheerReceived(new CheerReceivedEvent(RECEIVER, REQUESTER, CheerCategory.PRANK, "이정도면 알콜 중독이야"));

        verify(fcmSender).sendToTokens(
                List.of("token-1"), "♥️ 쿠키님이 한마디 남겼어요", "뭐라고 했는지 확인해 보세요",
                Map.of("landing", "cheers_received", "type", "cheer", "senderId", "20"));
    }

    @Test
    void 응원을_받아도_친구_알림이_꺼져있으면_발송하지_않는다() {
        when(userRepository.findById(RECEIVER)).thenReturn(Optional.of(user(RECEIVER, "receiver", false)));

        listener.onCheerReceived(new CheerReceivedEvent(RECEIVER, REQUESTER, CheerCategory.COMFORT, "그래 마실 수도 있지"));

        verifyNoInteractions(fcmSender);
    }
}
