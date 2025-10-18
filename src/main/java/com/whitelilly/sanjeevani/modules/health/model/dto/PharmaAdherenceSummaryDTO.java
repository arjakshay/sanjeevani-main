package com.whitelilly.sanjeevani.modules.health.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PharmaAdherenceSummaryDTO {
    private String drugName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalPatients;
    private Double averageAdherenceRate;
    private Map<String, DemographicAdherenceDTO> adherenceByDemographic;
}