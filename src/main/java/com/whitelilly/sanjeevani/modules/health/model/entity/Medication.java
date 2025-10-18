// modules/health/model/entity/Medication.java - Update with reminder fields
package com.whitelilly.sanjeevani.modules.health.model.entity;

import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "medications", schema = "health_data")
@Data
public class Medication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private String drugName;

    // Add these new fields for pharma company
    private String brandName;
    private String genericName;
    private String dosageForm;
    private String strength;
    private String prescribingPhysician;
    private LocalDate prescriptionDate;
    private Integer refillsRemaining = 0;
    private String pharmaCompany;
    private String ndcCode; // National Drug Code
    private Double adherenceThreshold = 80.0;

    private String dosage;
    private LocalTime intakeTime;

    @Column(name = "last_taken_at")
    private LocalDateTime lastTakenAt;

    @ElementCollection
    @CollectionTable(name = "medication_taken_dates", joinColumns = @JoinColumn(name = "medication_id"))
    @Column(name = "taken_date")
    private Set<LocalDate> takenDates = new HashSet<>();

    private boolean isActive = true;

    @Enumerated(EnumType.STRING)
    private Frequency frequency;

    private LocalDate startDate;
    private LocalDate endDate;
    private String instructions;

    // Reminder-specific fields
    private boolean remindersEnabled = true;
    private int reminderMinutesBefore = 30;

    @Enumerated(EnumType.STRING)
    private ReminderChannel reminderChannel = ReminderChannel.EMAIL;

    private LocalDateTime lastReminderSent;
    private int reminderSentCount = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum Frequency {
        DAILY,
        WEEKLY,
        BI_WEEKLY,
        MONTHLY,
        AS_NEEDED,
        CUSTOM
    }

    public enum ReminderChannel {
        EMAIL, SMS, PUSH, BOTH
    }

    public boolean isDueForReminder() {
        if (!isActive || !remindersEnabled) return false;

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderTime = LocalDateTime.of(LocalDate.now(), intakeTime)
                .minusMinutes(reminderMinutesBefore);

        return now.isAfter(reminderTime) &&
                now.isBefore(LocalDateTime.of(LocalDate.now(), intakeTime)) &&
                (lastReminderSent == null ||
                        lastReminderSent.toLocalDate().isBefore(LocalDate.now()));
    }

    public LocalDateTime getNextReminderTime() {
        return LocalDateTime.of(LocalDate.now(), intakeTime)
                .minusMinutes(reminderMinutesBefore);
    }
}