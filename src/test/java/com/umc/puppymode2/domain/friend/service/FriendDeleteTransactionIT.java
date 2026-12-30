package com.umc.puppymode2.domain.friend.service;

import com.umc.puppymode2.domain.cheer.entity.Cheer;
import com.umc.puppymode2.domain.cheer.entity.CheerTemplate;
import com.umc.puppymode2.domain.cheer.entity.enums.CheerCategory;
import com.umc.puppymode2.domain.cheer.repository.CheerRepository;
import com.umc.puppymode2.domain.cheer.repository.CheerTemplateRepository;
import com.umc.puppymode2.domain.friend.entity.Friendship;
import com.umc.puppymode2.domain.friend.exception.FriendErrorStatus;
import com.umc.puppymode2.domain.friend.repository.FriendshipRepository;
import com.umc.puppymode2.domain.notification.service.FcmSender;
import com.umc.puppymode2.domain.user.auth.enums.Provider;
import com.umc.puppymode2.domain.user.entity.User;
import com.umc.puppymode2.domain.user.entity.enums.UserStatus;
import com.umc.puppymode2.domain.user.repository.UserRepository;
import com.umc.puppymode2.global.exception.GeneralException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.spec.ECGenParameterSpec;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 친구 삭제의 동시 요청 처리를 실제 MySQL·Redis 컨테이너로 검증한다. (mock으로는 행 잠금과 0행 삭제를 재현할 수 없다)
 */
@Testcontainers
@SpringBootTest
class FriendDeleteTransactionIT {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0");

    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.jpa.properties.hibernate.hbm2ddl.auto", () -> "create-drop");
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        registry.add("auth.jwt.secret", FriendDeleteTransactionIT::randomJwtSecret);
        registry.add("auth.kakao.rest-api-key", () -> "test");
        registry.add("auth.kakao.redirect-uri", () -> "http://localhost/callback");
        registry.add("auth.apple.team-id", () -> "test");
        registry.add("auth.apple.client-id", () -> "test");
        registry.add("auth.apple.key-id", () -> "test");
        registry.add("auth.apple.private-key-lines[0]", FriendDeleteTransactionIT::testEcPrivateKeyBase64);
        registry.add("auth.apple.redirect-uri", () -> "https://localhost/callback");
    }

    @MockitoBean
    private FcmSender fcmSender;

    @Autowired private FriendCommandService friendCommandService;
    @Autowired private UserRepository userRepository;
    @Autowired private FriendshipRepository friendshipRepository;
    @Autowired private CheerRepository cheerRepository;
    @Autowired private CheerTemplateRepository cheerTemplateRepository;
    @Autowired private TransactionTemplate transactionTemplate;
    @Autowired private EntityManager entityManager;

    private Long me;
    private Long other;

    @BeforeEach
    void setUp() {
        me = saveUser("me").getUserId();
        other = saveUser("other").getUserId();
    }

    @AfterEach
    void tearDown() {
        cheerRepository.deleteAll();
        friendshipRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void 서로_동시에_친구를_삭제하면_하나만_성공하고_나머지는_404다() throws Exception {
        Long friendshipId = friendshipRepository.save(Friendship.of(me, other)).getFriendshipId();
        LocalDate today = LocalDate.now();
        cheerRepository.save(Cheer.of(me, other, anyTemplate(), today, LocalDateTime.now().plusDays(1)));

        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Object> results = new ArrayList<>();
        try {
            // 친구 관계 행을 먼저 잠가 두 요청이 모두 삭제 단계에서 기다리게 한 뒤, 잠금을 풀어 경쟁을 매번 재현한다.
            List<Future<Object>> futures = transactionTemplate.execute(status -> {
                entityManager.find(Friendship.class, friendshipId, LockModeType.PESSIMISTIC_WRITE);
                List<Future<Object>> submitted = List.of(
                        pool.submit(() -> runDelete(me, other)),
                        pool.submit(() -> runDelete(other, me)));
                sleep(1000);
                submitted.forEach(future -> assertFalse(future.isDone(), "삭제가 행 잠금을 기다리지 않았다"));
                return submitted;
            });
            for (Future<Object> future : futures) {
                results.add(future.get(30, TimeUnit.SECONDS));
            }
        } finally {
            // 검증이 실패해도 non-daemon 스레드가 남아 테스트 프로세스를 붙잡지 않도록 반드시 종료한다.
            pool.shutdownNow();
        }

        assertEquals(1, results.stream().filter("SUCCESS"::equals).count(), "결과: " + results);
        assertEquals(1, results.stream().filter(FriendErrorStatus.FRIENDSHIP_NOT_FOUND::equals).count(), "결과: " + results);
        assertFalse(friendshipRepository.existsByUserLowIdAndUserHighId(Math.min(me, other), Math.max(me, other)));
        assertFalse(cheerRepository.existsBySenderIdAndReceiverIdAndTargetDate(me, other, today));
    }

    // 성공이면 "SUCCESS", 실패면 GeneralException의 코드 또는 예외 자체를 돌려준다.
    private Object runDelete(Long userId, Long friendId) {
        try {
            friendCommandService.deleteFriend(userId, friendId);
            return "SUCCESS";
        } catch (GeneralException e) {
            return e.getCode();
        } catch (Exception e) {
            return e;
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private CheerTemplate anyTemplate() {
        return cheerTemplateRepository.findAll().stream().findFirst()
                .orElseGet(() -> cheerTemplateRepository.save(CheerTemplate.of(CheerCategory.values()[0], "테스트 응원", 1)));
    }

    private User saveUser(String name) {
        return userRepository.save(User.builder()
                .username(name)
                .email(name + "@test.com")
                .provider(Provider.KAKAO)
                .status(UserStatus.NORMAL)
                .build());
    }

    private static String randomJwtSecret() {
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().encodeToString(bytes);
    }

    private static String testEcPrivateKeyBase64() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"));
            KeyPair pair = generator.generateKeyPair();
            return Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
