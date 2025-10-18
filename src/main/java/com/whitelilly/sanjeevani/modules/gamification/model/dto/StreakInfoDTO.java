package com.whitelilly.sanjeevani.modules.gamification.model.dto;

import lombok.Data;

@Data
public class StreakInfoDTO {
    private int currentStreak;
    private int longestStreak;
    private boolean maintainedToday;
    private int daysToNextMilestone;
    private int nextMilestoneDays;
}
