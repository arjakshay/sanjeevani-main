package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.modules.health.model.dto.VitalsDTO;
import com.whitelilly.sanjeevani.modules.health.model.entity.HealthLog;
import com.whitelilly.sanjeevani.modules.health.model.entity.Vitals;
import com.whitelilly.sanjeevani.modules.health.repository.VitalsRepository;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VitalsService {
    private final VitalsRepository vitalsRepository;
    private final PatientService patientService;
    private final HealthLogService healthLogService;

    public VitalsDTO logBloodSugar(Long patientId, Double bloodSugar, Vitals.BloodSugarType type, String notes) {
        Patient patient = patientService.findById(patientId);

        Vitals vitals = new Vitals();
        vitals.setPatient(patient);
        vitals.setBloodSugar(bloodSugar);
        vitals.setMeasurementType(type);
        vitals.setNotes(notes);

        Vitals saved = vitalsRepository.save(vitals);

        // Log for gamification
        healthLogService.logAction(
                patient,
                HealthLog.ActionType.BLOOD_SUGAR_LOGGED,
                "Logged blood sugar: " + bloodSugar
        );

        return new VitalsDTO(saved);
    }

    public VitalsDTO logBloodPressure(Long patientId, Integer systolic, Integer diastolic, Integer pulse, String notes) {
        Patient patient = patientService.findById(patientId);

        Vitals vitals = new Vitals();
        vitals.setPatient(patient);
        vitals.setSystolic(systolic);
        vitals.setDiastolic(diastolic);
        vitals.setPulse(pulse);
        vitals.setNotes(notes);

        Vitals saved = vitalsRepository.save(vitals);

        // Log for gamification
        healthLogService.logAction(
                patient,
                HealthLog.ActionType.BLOOD_PRESSURE_LOGGED,
                "Logged BP: " + systolic + "/" + diastolic
        );

        return new VitalsDTO(saved);
    }

    public List<VitalsDTO> getPatientVitals(Long patientId) {
        Patient patient = patientService.findById(patientId);
        List<Vitals> vitals = vitalsRepository.findByPatientOrderByRecordedAtDesc(patient);
        return vitals.stream()
                .map(VitalsDTO::new)
                .collect(Collectors.toList());
    }

    public List<VitalsDTO> getRecentVitals(Long patientId, int days) {
        Patient patient = patientService.findById(patientId);
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        List<Vitals> vitals = vitalsRepository.findRecentVitals(patient, startDate);
        return vitals.stream()
                .map(VitalsDTO::new)
                .collect(Collectors.toList());
    }
}