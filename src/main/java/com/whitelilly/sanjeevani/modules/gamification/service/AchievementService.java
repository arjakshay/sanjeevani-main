package com.whitelilly.sanjeevani.modules.gamification.service;

import com.whitelilly.sanjeevani.modules.gamification.model.dto.AchievementDTO;
import com.whitelilly.sanjeevani.modules.gamification.model.entity.Achievement;
import com.whitelilly.sanjeevani.modules.gamification.repository.AchievementRepository;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AchievementService {
    private final AchievementRepository achievementRepository;
    private final PatientService patientService;

    public List<AchievementDTO> getPatientAchievements(Long patientId) {
        Patient patient = patientService.findById(patientId);
        List<Achievement> earned = achievementRepository.findByPatient(patient);

        List<AchievementDTO> allAchievements = getAllPossibleAchievements();

        // Mark which achievements are earned
        for (AchievementDTO achievement : allAchievements) {
            boolean isEarned = earned.stream()
                    .anyMatch(e -> e.getType() == achievement.getType());
            achievement.setEarned(isEarned);
        }

        return allAchievements;
    }

    private List<AchievementDTO> getAllPossibleAchievements() {
        List<AchievementDTO> achievements = new ArrayList<>();

        achievements.add(new AchievementDTO(
                "7-Day Streak", "Maintain your health routine for 7 consecutive days",
                "🔥", 50, Achievement.AchievementType.STREAK_7_DAYS
        ));

        achievements.add(new AchievementDTO(
                "30-Day Streak", "Maintain your health routine for 30 consecutive days",
                "🌟", 100, Achievement.AchievementType.STREAK_30_DAYS
        ));

        achievements.add(new AchievementDTO(
                "90-Day Streak", "Maintain your health routine for 90 consecutive days",
                "💎", 250, Achievement.AchievementType.STREAK_90_DAYS
        ));

        achievements.add(new AchievementDTO(
                "Medication Master", "Take all medications on time for a full week",
                "💊", 75, Achievement.AchievementType.MEDICATION_PERFECT_WEEK
        ));

        achievements.add(new AchievementDTO(
                "Vital Tracker", "Log your vitals for 14 consecutive days",
                "📊", 60, Achievement.AchievementType.VITAL_LOGGING_STREAK
        ));

        achievements.add(new AchievementDTO(
                "Weight Goal", "Reach your target weight goal",
                "⚖️", 80, Achievement.AchievementType.WEIGHT_GOAL
        ));

        achievements.add(new AchievementDTO(
                "Sugar Control", "Maintain healthy blood sugar levels for a month",
                "🩸", 120, Achievement.AchievementType.BLOOD_SUGAR_CONTROL
        ));

        achievements.add(new AchievementDTO(
                "Pressure Control", "Maintain healthy blood pressure for a month",
                "❤️", 120, Achievement.AchievementType.BLOOD_PRESSURE_CONTROL
        ));

        return achievements;
    }
}