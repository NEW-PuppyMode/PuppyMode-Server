package com.umc.puppymode2.domain.friend.dto;

import com.umc.puppymode2.domain.puppy.entity.PuppyType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FriendListResponseDTO {

    private int count; // 친구 수 (「내 친구 N」)
    private List<Item> friends;

    @Schema(name = "FriendListItem")
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Item {
        private Long userId;
        private String username;
        private String puppyName;
        private Integer level;
        @Schema(description = "BICHON / SHIBA / CORGI / POODLE (강아지가 없으면 null)", example = "SHIBA", nullable = true)
        private PuppyType puppyType; // 강아지가 없으면 null
        private FriendDrinkStatus drinkStatus;
        private Cheer cheer;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Cheer {
        private FriendCheerState state;
        // ACTIVE일 때만 응원 대상 날짜(대표 기록 날짜: 오늘 기록이 있으면 오늘, 없으면 어제), 그 외에는 null
        private LocalDate targetDate;
    }
}
