package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.modules.gamification.service.GamificationService;
import com.whitelilly.sanjeevani.modules.health.model.entity.HealthLog;
import com.whitelilly.sanjeevani.modules.health.repository.HealthLogRepository;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HealthLogService {
    private final HealthLogRepository healthLogRepository;
    private final GamificationService gamificationService;

    public void logAction(Patient patient, HealthLog.ActionType actionType, String description) {
        HealthLog log = new HealthLog();
        log.setPatient(patient);
        log.setActionType(actionType);
        log.setDescription(description);
        log.setPointsEarned(calculatePoints(actionType));

        healthLogRepository.save(log);

        // Trigger gamification
        gamificationService.processHealthAction(patient.getId(), actionType);
    }

    private int calculatePoints(HealthLog.ActionType actionType) {
        return switch (actionType) {
            case MEDICATION_TAKEN -> 10;
            case BLOOD_SUGAR_LOGGED, BLOOD_PRESSURE_LOGGED -> 5;
            case WEIGHT_LOGGED -> 3;
            case SYMPTOM_REPORTED -> 2;
            default -> 0;
        };
    }

    public int getMedicationsTakenToday(Patient patient) {
        return healthLogRepository.countMedicationsTakenOnDate(patient, LocalDate.now());
    }

    public int getTotalPoints(Patient patient) {
        // This would be better implemented with a SQL query
        List<HealthLog> logs = healthLogRepository.findByPatientOrderByCreatedAtDesc(patient);
        return logs.stream().mapToInt(HealthLog::getPointsEarned).sum();
    }
}
