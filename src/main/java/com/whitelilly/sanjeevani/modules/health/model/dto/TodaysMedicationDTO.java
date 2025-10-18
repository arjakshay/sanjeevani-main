package com.whitelilly.sanjeevani.modules.health.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodaysMedicationDTO {
    private MedicationDTO medication;
    private boolean takenToday;
    private LocalDateTime lastTakenAt;
}