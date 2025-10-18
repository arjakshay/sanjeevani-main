// modules/health/model/dto/PatientAdherenceReportDTO.java
package com.whitelilly.sanjeevani.modules.health.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientAdherenceReportDTO {
    private Long patientId;
    private String patientName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double overallAdherenceRate;
    private List<MedicationAdherenceDTO> medicationAdherence;
    private LocalDateTime generatedAt;
}