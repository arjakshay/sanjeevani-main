package com.whitelilly.sanjeevani.modules.gamification.model.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "rewards", schema = "gamification")
@Data
public class Reward {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private int pointsCost;
    private String category;
    private boolean isActive = true;

    @Enumerated(EnumType.STRING)
    private RewardType type;

    private String imageUrl;

    public enum RewardType {
        BADGE,
        AVATAR_ITEM,
        THEME,
        CUSTOMIZATION,
        REAL_WORLD
    }
}