package com.whitelilly.sanjeevani.modules.gamification.model.entity;


import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patient_progress", schema = "gamification")
@Data
public class PatientProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private int currentStreak = 0;
    private int longestStreak = 0;
    private int totalPoints = 0;
    private int level = 1;

    @Column(columnDefinition = "TEXT")
    private String gardenState = "{\"treeLevel\": 1, \"flowers\": [], \"health\": 100}";

    private LocalDate lastActivityDate;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
