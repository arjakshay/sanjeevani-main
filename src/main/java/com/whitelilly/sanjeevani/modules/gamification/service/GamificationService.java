package com.whitelilly.sanjeevani.modules.gamification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.whitelilly.sanjeevani.common.exceptions.BusinessException;
import com.whitelilly.sanjeevani.modules.gamification.model.dto.LifeGardenStateDTO;
import com.whitelilly.sanjeevani.modules.gamification.model.entity.Achievement;
import com.whitelilly.sanjeevani.modules.gamification.model.entity.PatientProgress;
import com.whitelilly.sanjeevani.modules.gamification.repository.AchievementRepository;
import com.whitelilly.sanjeevani.modules.gamification.repository.PatientProgressRepository;
import com.whitelilly.sanjeevani.modules.health.model.entity.HealthLog;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class GamificationService {
    private final PatientProgressRepository progressRepository;
    private final AchievementRepository achievementRepository;
    private final PatientService patientService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void processHealthAction(Long patientId, HealthLog.ActionType actionType) {
        Patient patient = patientService.findById(patientId);
        PatientProgress progress = getOrCreateProgress(patient);

        // Update streak
        updateStreak(progress);

        // Add points based on action
        int points = calculatePoints(actionType);
        progress.setTotalPoints(progress.getTotalPoints() + points);

        // Update garden
        updateGarden(progress, actionType);

        // Check for achievements
        checkAchievements(patient, progress);

        progressRepository.save(progress);
    }

    private PatientProgress getOrCreateProgress(Patient patient) {
        return progressRepository.findByPatient(patient)
                .orElseGet(() -> {
                    PatientProgress newProgress = new PatientProgress();
                    newProgress.setPatient(patient);
                    newProgress.setGardenState(createInitialGardenState());
                    return progressRepository.save(newProgress);
                });
    }

    private void updateStreak(PatientProgress progress) {
        LocalDate today = LocalDate.now();
        LocalDate lastActivity = progress.getLastActivityDate();

        if (lastActivity == null) {
            // First activity
            progress.setCurrentStreak(1);
        } else if (lastActivity.equals(today.minusDays(1))) {
            // Consecutive day
            progress.setCurrentStreak(progress.getCurrentStreak() + 1);
        } else if (lastActivity.equals(today)) {
            // Already updated today
            return;
        } else {
            // Streak broken
            progress.setCurrentStreak(1);
        }

        progress.setLastActivityDate(today);

        // Update longest streak
        if (progress.getCurrentStreak() > progress.getLongestStreak()) {
            progress.setLongestStreak(progress.getCurrentStreak());
        }
    }

    private int calculatePoints(HealthLog.ActionType actionType) {
        return switch (actionType) {
            case MEDICATION_TAKEN -> 10;
            case BLOOD_SUGAR_LOGGED, BLOOD_PRESSURE_LOGGED -> 8;
            case WEIGHT_LOGGED -> 5;
            case SYMPTOM_REPORTED -> 3;
            default -> 0;
        };
    }

    private void updateGarden(PatientProgress progress, HealthLog.ActionType actionType) {
        try {
            LifeGardenStateDTO garden = objectMapper.readValue(progress.getGardenState(), LifeGardenStateDTO.class);

            // Update tree health based on consistency
            garden.setTreeHealth(Math.min(100, garden.getTreeHealth() + 2));

            // Level up tree based on points
            int newLevel = Math.min(10, (progress.getTotalPoints() / 100) + 1);
            if (newLevel > garden.getTreeLevel()) {
                garden.setTreeLevel(newLevel);
                // Add a new flower when leveling up
                addRandomFlower(garden);
            }

            // Occasionally add animals
            if (new Random().nextInt(10) == 0) {
                addRandomAnimal(garden);
            }

            progress.setGardenState(objectMapper.writeValueAsString(garden));

        } catch (JsonProcessingException e) {
            log.error("Error updating garden state", e);
        }
    }

    private void addRandomFlower(LifeGardenStateDTO garden) {
        String[] flowerTypes = {"rose", "tulip", "sunflower", "daisy", "lily"};
        String[] colors = {"red", "yellow", "pink", "white", "purple"};

        LifeGardenStateDTO.GardenFlower flower = new LifeGardenStateDTO.GardenFlower();
        flower.setType(flowerTypes[new Random().nextInt(flowerTypes.length)]);
        flower.setColor(colors[new Random().nextInt(colors.length)]);
        flower.setX(new Random().nextInt(80) + 10); // 10-90
        flower.setY(new Random().nextInt(80) + 10); // 10-90

        if (garden.getFlowers() == null) {
            garden.setFlowers(new ArrayList<>());
        }
        garden.getFlowers().add(flower);
    }

    private void addRandomAnimal(LifeGardenStateDTO garden) {
        String[] animals = {"butterfly", "bird", "rabbit", "squirrel"};

        LifeGardenStateDTO.GardenAnimal animal = new LifeGardenStateDTO.GardenAnimal();
        animal.setType(animals[new Random().nextInt(animals.length)]);
        animal.setName("Friend");
        animal.setX(new Random().nextInt(80) + 10);
        animal.setY(new Random().nextInt(80) + 10);

        if (garden.getAnimals() == null) {
            garden.setAnimals(new ArrayList<>());
        }
        garden.getAnimals().add(animal);
    }

    private void checkAchievements(Patient patient, PatientProgress progress) {
        checkStreakAchievements(patient, progress);
        checkMedicationAchievements(patient, progress);
    }

    private void checkStreakAchievements(Patient patient, PatientProgress progress) {
        int streak = progress.getCurrentStreak();

        if (streak >= 7 && !achievementRepository.existsByPatientAndType(patient, Achievement.AchievementType.STREAK_7_DAYS)) {
            grantAchievement(patient, "7-Day Streak", "Maintained a 7-day activity streak",
                    "🏆", 50, Achievement.AchievementType.STREAK_7_DAYS);
        }

        if (streak >= 30 && !achievementRepository.existsByPatientAndType(patient, Achievement.AchievementType.STREAK_30_DAYS)) {
            grantAchievement(patient, "30-Day Streak", "Maintained a 30-day activity streak",
                    "🌟", 100, Achievement.AchievementType.STREAK_30_DAYS);
        }
    }

    private void checkMedicationAchievements(Patient patient, PatientProgress progress) {
        // This would integrate with medication service to check for perfect weeks
        // For now, we'll just demonstrate the pattern
    }

    private void grantAchievement(Patient patient, String name, String description,
                                  String icon, int points, Achievement.AchievementType type) {
        Achievement achievement = new Achievement();
        achievement.setPatient(patient);
        achievement.setName(name);
        achievement.setDescription(description);
        achievement.setIcon(icon);
        achievement.setPointsReward(points);
        achievement.setType(type);

        achievementRepository.save(achievement);

        // Add achievement points to total
        progressRepository.findByPatient(patient).ifPresent(progress -> {
            progress.setTotalPoints(progress.getTotalPoints() + points);
            progressRepository.save(progress);
        });
    }

    public LifeGardenStateDTO getGardenState(Long patientId) {
        PatientProgress progress = progressRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("Patient progress not found"));

        try {
            return objectMapper.readValue(progress.getGardenState(), LifeGardenStateDTO.class);
        } catch (JsonProcessingException e) {
            log.error("Error reading garden state", e);
            return createDefaultGardenState();
        }
    }

    public int getCurrentStreak(Long patientId) {
        PatientProgress progress = progressRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("Patient progress not found"));
        return progress.getCurrentStreak();
    }

    public int getTotalPoints(Long patientId) {
        PatientProgress progress = progressRepository.findByPatientId(patientId)
                .orElseThrow(() -> new BusinessException("Patient progress not found"));
        return progress.getTotalPoints();
    }

    private String createInitialGardenState() {
        LifeGardenStateDTO garden = createDefaultGardenState();
        try {
            return objectMapper.writeValueAsString(garden);
        } catch (JsonProcessingException e) {
            log.error("Error creating initial garden state", e);
            return "{}";
        }
    }

    private LifeGardenStateDTO createDefaultGardenState() {
        LifeGardenStateDTO garden = new LifeGardenStateDTO();
        garden.setTreeLevel(1);
        garden.setTreeHealth(100);
        garden.setFlowers(new ArrayList<>());
        garden.setAnimals(new ArrayList<>());
        garden.setCurrentStreak(0);
        garden.setTotalPoints(0);
        garden.setLevel(1);
        return garden;
    }
}