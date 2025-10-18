// modules/health/model/dto/UpdateMedicationRequest.java
package com.whitelilly.sanjeevani.modules.health.model.dto;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class UpdateMedicationRequest {
    private String drugName;
    private String dosage;
    private LocalTime intakeTime;
    private Medication.Frequency frequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private String instructions;
    private Integer refillsRemaining;
}