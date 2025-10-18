package com.whitelilly.sanjeevani.modules.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "medication_reminders", schema = "health_data")
@Data
public class MedicationReminder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "medication_id")
    private Medication medication;

    private LocalDateTime scheduledTime;
    private LocalDateTime sentTime;

    @Enumerated(EnumType.STRING)
    private ReminderStatus status = ReminderStatus.PENDING;

    private String channel; // EMAIL, SMS, PUSH
    private String recipient; // email or phone number

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum ReminderStatus {
        PENDING, SENT, FAILED, CANCELLED
    }

    public boolean isOverdue() {
        return status == ReminderStatus.PENDING &&
                LocalDateTime.now().isAfter(scheduledTime.plusMinutes(30));
    }
}