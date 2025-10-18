package com.whitelilly.sanjeevani.modules.health.model.entity;

import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "health_logs", schema = "health_data")
@Data
public class HealthLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    private String description;
    private Integer pointsEarned;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum ActionType {
        MEDICATION_TAKEN,
        MEDICATION_MISSED,
        VITAL_LOGGED,
        BLOOD_SUGAR_LOGGED,
        BLOOD_PRESSURE_LOGGED,
        WEIGHT_LOGGED,
        SYMPTOM_REPORTED
    }
}