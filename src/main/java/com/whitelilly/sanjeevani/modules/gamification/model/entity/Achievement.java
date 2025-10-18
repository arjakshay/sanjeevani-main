package com.whitelilly.sanjeevani.modules.gamification.model.entity;

import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "achievements", schema = "gamification")
@Data
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private String name;
    private String description;
    private String icon;
    private int pointsReward;

    @Enumerated(EnumType.STRING)
    private AchievementType type;

    @CreationTimestamp
    private LocalDateTime earnedAt;

    public enum AchievementType {
        STREAK_7_DAYS,
        STREAK_30_DAYS,
        STREAK_90_DAYS,
        MEDICATION_PERFECT_WEEK,
        VITAL_LOGGING_STREAK,
        WEIGHT_GOAL,
        BLOOD_SUGAR_CONTROL,
        BLOOD_PRESSURE_CONTROL
    }
}
