// modules/health/model/dto/MedicationAdherenceDTO.java
package com.whitelilly.sanjeevani.modules.health.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicationAdherenceDTO {
    private Long medicationId;
    private String medicationName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long totalDays;
    private Long scheduledDays;
    private Long takenDays;
    private Double adherenceRate;
    private Double adherenceThreshold;
    private Boolean meetsThreshold;
    private LocalDateTime lastCalculated;
}