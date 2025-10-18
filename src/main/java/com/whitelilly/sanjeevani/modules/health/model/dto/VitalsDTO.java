package com.whitelilly.sanjeevani.modules.health.model.dto;

import com.whitelilly.sanjeevani.modules.health.model.entity.Vitals;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VitalsDTO {
    private Long id;
    private Double bloodSugar;
    private Vitals.BloodSugarType measurementType;
    private Integer systolic;
    private Integer diastolic;
    private Integer pulse;
    private Double weight;
    private String notes;
    private LocalDateTime recordedAt;

    public VitalsDTO(Vitals vitals) {
        this.id = vitals.getId();
        this.bloodSugar = vitals.getBloodSugar();
        this.measurementType = vitals.getMeasurementType();
        this.systolic = vitals.getSystolic();
        this.diastolic = vitals.getDiastolic();
        this.pulse = vitals.getPulse();
        this.weight = vitals.getWeight();
        this.notes = vitals.getNotes();
        this.recordedAt = vitals.getRecordedAt();
    }
}