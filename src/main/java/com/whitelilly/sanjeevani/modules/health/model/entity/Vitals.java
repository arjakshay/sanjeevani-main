package com.whitelilly.sanjeevani.modules.health.model.entity;

import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "vitals", schema = "health_data")
@Data
public class Vitals {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    // Blood Sugar
    private Double bloodSugar;

    @Enumerated(EnumType.STRING)
    private BloodSugarType measurementType;

    // Blood Pressure
    private Integer systolic;
    private Integer diastolic;
    private Integer pulse;

    // Weight
    private Double weight;

    private String notes;

    @CreationTimestamp
    private LocalDateTime recordedAt;

    public enum BloodSugarType {
        FASTING, POST_PRANDIAL, RANDOM, BEFORE_MEAL, AFTER_MEAL
    }
}