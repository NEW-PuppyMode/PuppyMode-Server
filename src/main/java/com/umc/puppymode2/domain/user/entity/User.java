package com.umc.puppymode2.domain.user.entity;

import com.umc.puppymode2.domain.advice.entity.Advice;
import com.umc.puppymode2.domain.common.BaseEntity;
import com.umc.puppymode2.domain.drinkhistory.entity.DrinkHistory;
import com.umc.puppymode2.domain.puppy.entity.Puppy;
import com.umc.puppymode2.domain.terms.entity.TermsAgreement;
import com.umc.puppymode2.domain.user.auth.enums.Provider;
import com.umc.puppymode2.domain.user.entity.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "`user`")
@DynamicUpdate
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String username;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Provider provider;

    @Column(nullable = false)
    private boolean receiveNotifications = false;

    @Column(nullable = false)
    @ColumnDefault("true")
    private boolean receiveFriendNotifications = true;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Column(name = "is_custom_name", nullable = false)
    private boolean isCustomName = false;

    @Column(nullable = false)
    private boolean tutorialShown = false;

    private LocalDateTime withdrawnAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SocialAuth> socialAuths = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DrinkHistory> drinkHistories = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TermsAgreement> termsAgreements = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Advice> advices = new ArrayList<>();

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Puppy puppy;

    public void addSocialAuth(SocialAuth socialAuth) {
        socialAuths.add(socialAuth);
        socialAuth.setUser(this);
    }

    public void removeSocialAuth(SocialAuth socialAuth) {
        socialAuths.remove(socialAuth);
        socialAuth.setUser(null);
    }

    @Builder
    public User(String username,
                String email,
                Provider provider,
                boolean receiveNotifications,
                UserStatus status,
                boolean isCustomName) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("이름은 필수입니다.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("이메일은 필수입니다.");
        }
        if (provider == null) {
            throw new IllegalArgumentException("Provider는 필수입니다.");
        }
        if (status == null) {
            throw new IllegalArgumentException("상태 값은 필수입니다.");
        }

        this.username = username;
        this.email = email;
        this.provider = provider;
        this.receiveNotifications = receiveNotifications;
        this.status = status;
        this.isCustomName = isCustomName;
    }

    public void updateCustomUsername(String username) {
        this.username = username;
        this.isCustomName = true;
    }

    public void updateProviderUsername(String username) {
        this.username = username;
    }

    public void updateNotificationSetting(boolean receiveNotifications) {
        this.receiveNotifications = receiveNotifications;
    }

    public void updateFriendNotificationSetting(boolean receiveFriendNotifications) {
        this.receiveFriendNotifications = receiveFriendNotifications;
    }
}
