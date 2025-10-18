// modules/health/model/dto/MedicationDTO.java
package com.whitelilly.sanjeevani.modules.health.model.dto;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class MedicationDTO {
    private Long id;
    private String drugName;
    private String dosage;
    private LocalTime intakeTime;
    private boolean isActive;
    private Medication.Frequency frequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private String instructions;

    // Reminder fields
    private boolean remindersEnabled;
    private int reminderMinutesBefore;
    private Medication.ReminderChannel reminderChannel;
    private LocalTime reminderTime; // Calculated field

    public MedicationDTO(Medication medication) {
        this.id = medication.getId();
        this.drugName = medication.getDrugName();
        this.dosage = medication.getDosage();
        this.intakeTime = medication.getIntakeTime();
        this.isActive = medication.isActive();
        this.frequency = medication.getFrequency();
        this.startDate = medication.getStartDate();
        this.endDate = medication.getEndDate();
        this.instructions = medication.getInstructions();
        this.remindersEnabled = medication.isRemindersEnabled();
        this.reminderMinutesBefore = medication.getReminderMinutesBefore();
        this.reminderChannel = medication.getReminderChannel();
        this.reminderTime = medication.getIntakeTime().minusMinutes(medication.getReminderMinutesBefore());
    }
}