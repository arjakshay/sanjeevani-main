package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.modules.gamification.service.GamificationService;
import com.whitelilly.sanjeevani.modules.health.model.dto.HealthSummaryDTO;
import com.whitelilly.sanjeevani.modules.health.model.dto.MedicationDTO;
import com.whitelilly.sanjeevani.modules.health.model.dto.VitalsDTO;
import com.whitelilly.sanjeevani.modules.health.model.entity.Vitals;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HealthSummaryService {
    private final PatientService patientService;
    private final MedicationService medicationService;
    private final VitalsService vitalsService;
    private final HealthLogService healthLogService;
    private final GamificationService gamificationService;

    public HealthSummaryDTO getHealthSummary(Long patientId) {
        Patient patient = patientService.findById(patientId);

        HealthSummaryDTO summary = new HealthSummaryDTO();
        summary.setPatientId(patientId);

        // Medications
        List<MedicationDTO> activeMeds = medicationService.getActiveMedications(patientId);
        summary.setActiveMedications(activeMeds.size());
        summary.setMedicationsTakenToday(healthLogService.getMedicationsTakenToday(patient));
        summary.setTodaysMedications(activeMeds);

        // Vitals
        List<VitalsDTO> recentVitals = vitalsService.getRecentVitals(patientId, 7);
        summary.setRecentVitals(recentVitals);

        // Latest readings
        Vitals latestSugar = getLatestBloodSugar(patient);
        if (latestSugar != null) {
            summary.setLastBloodSugar(latestSugar.getBloodSugar());
        }

        Vitals latestBP = getLatestBloodPressure(patient);
        if (latestBP != null) {
            summary.setLastBloodPressure(latestBP.getSystolic() + "/" + latestBP.getDiastolic());
        }

        // Gamification
        summary.setStreakDays(gamificationService.getCurrentStreak(patientId));
        summary.setTotalPoints(healthLogService.getTotalPoints(patient));

        return summary;
    }

    private Vitals getLatestBloodSugar(Patient patient) {
        // This would use the repository method we defined
        // For now, we'll get from recent vitals
        List<VitalsDTO> recent = vitalsService.getRecentVitals(patient.getId(), 1);
        return recent.stream()
                .filter(v -> v.getBloodSugar() != null)
                .findFirst()
                .map(this::convertToEntity)
                .orElse(null);
    }

    private Vitals getLatestBloodPressure(Patient patient) {
        List<VitalsDTO> recent = vitalsService.getRecentVitals(patient.getId(), 1);
        return recent.stream()
                .filter(v -> v.getSystolic() != null)
                .findFirst()
                .map(this::convertToEntity)
                .orElse(null);
    }

    private Vitals convertToEntity(VitalsDTO dto) {
        Vitals vitals = new Vitals();
        vitals.setBloodSugar(dto.getBloodSugar());
        vitals.setSystolic(dto.getSystolic());
        vitals.setDiastolic(dto.getDiastolic());
        vitals.setPulse(dto.getPulse());
        return vitals;
    }
}
