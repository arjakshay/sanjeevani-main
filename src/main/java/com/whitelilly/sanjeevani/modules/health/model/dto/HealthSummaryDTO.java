package com.whitelilly.sanjeevani.modules.health.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class HealthSummaryDTO {
    private Long patientId;
    private int activeMedications;
    private int medicationsTakenToday;
    private Double lastBloodSugar;
    private String lastBloodPressure;
    private Double lastWeight;
    private int streakDays;
    private int totalPoints;

    private List<MedicationDTO> todaysMedications;
    private List<VitalsDTO> recentVitals;
}