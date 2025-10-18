package com.whitelilly.sanjeevani.modules.health.model.dto;

import com.whitelilly.sanjeevani.modules.health.model.entity.Vitals;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BloodSugarRequest {
    @NotNull(message = "Blood sugar value is required")
    private Double bloodSugar;

    @NotNull(message = "Measurement type is required")
    private Vitals.BloodSugarType measurementType;

    private String notes;
}