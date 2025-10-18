// modules/health/service/PharmaAnalyticsService.java
package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import com.whitelilly.sanjeevani.modules.user.model.entity.DemographicData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
public class PharmaAnalyticsService {

    public void trackPrescription(Medication medication, String eventType, DemographicData demographic) {
        Map<String, Object> analyticsData = Map.of(
                "medication_id", medication.getId(),
                "drug_name", medication.getDrugName(),
                "brand_name", medication.getBrandName(),
                "pharma_company", medication.getPharmaCompany(),
                "ndc_code", medication.getNdcCode(),
                "dosage", medication.getDosage(),
                "frequency", medication.getFrequency(),
                "event_type", eventType,
                "patient_demographics", extractDemographicSummary(demographic),
                "timestamp", LocalDateTime.now()
        );

        log.info("PHARMA_ANALYTICS - Prescription {}: {}", eventType, analyticsData);

        // In production, this would send data to:
        // 1. Pharma CRM system
        // 2. Real-world evidence (RWE) platform
        // 3. Clinical trial matching system
        // 4. Market research database
    }

    public void trackMedicationUpdate(Medication medication, Map<String, Object> changes, String updateType) {
        Map<String, Object> analyticsData = Map.of(
                "medication_id", medication.getId(),
                "drug_name", medication.getDrugName(),
                "update_type", updateType,
                "changes", changes,
                "timestamp", LocalDateTime.now()
        );

        log.info("PHARMA_ANALYTICS - Medication Update: {}", analyticsData);

        // Track dosage changes, discontinuations, etc. for pharmacovigilance
    }

    public void trackMedicationIntake(Medication medication, LocalDateTime takenAt, DemographicData demographic) {
        Map<String, Object> analyticsData = Map.of(
                "medication_id", medication.getId(),
                "drug_name", medication.getDrugName(),
                "pharma_company", medication.getPharmaCompany(),
                "intake_time", takenAt,
                "scheduled_time", medication.getIntakeTime(),
                "adherence_timing", calculateTimingAdherence(medication, takenAt),
                "patient_demographics", extractDemographicSummary(demographic),
                "timestamp", LocalDateTime.now()
        );

        log.info("PHARMA_ANALYTICS - Medication Intake: {}", analyticsData);

        // Track for:
        // 1. Adherence analytics
        // 2. Peak sales hour analysis
        // 3. Regional adherence patterns
        // 4. Demographic effectiveness correlations
    }

    public void trackAdherenceMetrics(Long medicationId, Double adherenceRate, String demographicGroup) {
        Map<String, Object> analyticsData = Map.of(
                "medication_id", medicationId,
                "adherence_rate", adherenceRate,
                "demographic_group", demographicGroup,
                "timestamp", LocalDateTime.now()
        );

        log.info("PHARMA_ANALYTICS - Adherence Metrics: {}", analyticsData);

        // Track for:
        // 1. Product performance by demographic
        // 2. Market share analysis
        // 3. Patient support program effectiveness
    }

    private Map<String, Object> extractDemographicSummary(DemographicData demographic) {
        if (demographic == null) {
            return Map.of("group", "UNKNOWN");
        }

        return Map.of(
                "age_group", demographic.getAge() != null ? getAgeGroup(demographic.getAge()) : "UNKNOWN",
                "gender", demographic.getGender() != null ? demographic.getGender().name() : "UNKNOWN",
                "region", demographic.getGeographicRegion() != null ? demographic.getGeographicRegion() : "UNKNOWN",
                "has_insurance", demographic.getHasInsurance() != null ? demographic.getHasInsurance() : false,
                "bmi_category", getBmiCategory(demographic.getBmi()),
                "smoker", demographic.getSmoker() != null ? demographic.getSmoker() : false
        );
    }

    private String getAgeGroup(Integer age) {
        if (age == null) return "UNKNOWN";
        if (age < 25) return "18-24";
        if (age < 35) return "25-34";
        if (age < 45) return "35-44";
        if (age < 55) return "45-54";
        if (age < 65) return "55-64";
        return "65+";
    }

    private String getBmiCategory(Double bmi) {
        if (bmi == null) return "UNKNOWN";
        if (bmi < 18.5) return "UNDERWEIGHT";
        if (bmi < 25) return "NORMAL";
        if (bmi < 30) return "OVERWEIGHT";
        return "OBESE";
    }

    private String calculateTimingAdherence(Medication medication, LocalDateTime takenAt) {
        if (medication.getIntakeTime() == null) return "UNKNOWN";

        LocalDateTime scheduledTime = LocalDateTime.of(takenAt.toLocalDate(), medication.getIntakeTime());
        long minutesDifference = java.time.Duration.between(scheduledTime, takenAt).toMinutes();

        if (Math.abs(minutesDifference) <= 30) return "ON_TIME";
        if (Math.abs(minutesDifference) <= 120) return "ACCEPTABLE";
        return "LATE";
    }
}