package com.whitelilly.sanjeevani.modules.health.model.dto;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class DemographicAdherenceDTO {
    private List<Double> adherenceRates = new ArrayList<>();
    private Integer patientCount = 0;
    private Double averageAdherence = 0.0;

    public void addAdherenceData(Double adherenceRate) {
        this.adherenceRates.add(adherenceRate);
        this.patientCount++;
        this.averageAdherence = adherenceRates.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }
}