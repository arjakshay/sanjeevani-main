package com.whitelilly.sanjeevani.modules.user.model.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Embeddable
@Data
public class DemographicData {
    private Integer age;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String ethnicity;
    private String race;
    private String geographicRegion;
    private String socioeconomicStatus;
    private String educationLevel;
    private String employmentStatus;
    private Boolean hasInsurance;
    private String insuranceType;
    private Double bmi;
    private Boolean smoker;
    private Boolean diabetic;
    private Boolean hypertensive;

    // Medical history
    private String primaryDiagnosis;
    private String comorbidities;
    private Integer yearsSinceDiagnosis;

    // Treatment history
    private Integer previousTreatmentsCount;
    private Boolean treatmentNaive;

    public enum Gender {
        MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY
    }

    public String getDemographicGroup() {
        return String.format("%s-%s-%s",
                ageGroup(age),
                gender != null ? gender.name() : "UNKNOWN",
                geographicRegion != null ? geographicRegion : "UNKNOWN");
    }

    private String ageGroup(Integer age) {
        if (age == null) return "UNKNOWN";
        if (age < 18) return "UNDER_18";
        if (age < 30) return "18_29";
        if (age < 45) return "30_44";
        if (age < 60) return "45_59";
        return "60_PLUS";
    }
}