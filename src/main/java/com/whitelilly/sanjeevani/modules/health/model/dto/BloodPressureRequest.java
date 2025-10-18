package com.whitelilly.sanjeevani.modules.health.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BloodPressureRequest {
    @NotNull(message = "Systolic value is required")
    private Integer systolic;

    @NotNull(message = "Diastolic value is required")
    private Integer diastolic;

    @NotNull(message = "Pulse value is required")
    private Integer pulse;

    private String notes;
}