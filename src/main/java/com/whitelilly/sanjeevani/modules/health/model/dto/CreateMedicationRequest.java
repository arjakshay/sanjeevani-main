// modules/health/model/dto/CreateMedicationRequest.java - Add new fields
package com.whitelilly.sanjeevani.modules.health.model.dto;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateMedicationRequest {
    @NotBlank
    private String drugName;

    // New pharma fields
    private String brandName;
    private String genericName;
    private String dosageForm;
    private String strength;
    private String prescribingPhysician;
    private LocalDate prescriptionDate;
    private Integer refillsRemaining = 0;
    private String pharmaCompany;
    private String ndcCode;

    private String dosage;

    @NotNull
    private LocalTime intakeTime;

    @NotNull
    private Medication.Frequency frequency;

    @NotNull
    private LocalDate startDate;

    private LocalDate endDate;
    private String instructions;
    private boolean remindersEnabled = true;
    private int reminderMinutesBefore = 30;
    private Medication.ReminderChannel reminderChannel = Medication.ReminderChannel.EMAIL;
}