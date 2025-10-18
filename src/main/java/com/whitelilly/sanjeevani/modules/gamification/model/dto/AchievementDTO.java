package com.whitelilly.sanjeevani.modules.gamification.model.dto;

import com.whitelilly.sanjeevani.modules.gamification.model.entity.Achievement;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AchievementDTO {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private int pointsReward;
    private Achievement.AchievementType type;
    private LocalDateTime earnedAt;
    private boolean earned;

    public AchievementDTO(Achievement achievement) {
        this.id = achievement.getId();
        this.name = achievement.getName();
        this.description = achievement.getDescription();
        this.icon = achievement.getIcon();
        this.pointsReward = achievement.getPointsReward();
        this.type = achievement.getType();
        this.earnedAt = achievement.getEarnedAt();
        this.earned = true;
    }

    // Constructor for unearned achievements
    public AchievementDTO(String name, String description, String icon, int pointsReward,
                          Achievement.AchievementType type) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.pointsReward = pointsReward;
        this.type = type;
        this.earned = false;
    }
}