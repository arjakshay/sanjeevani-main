package com.whitelilly.sanjeevani.modules.user.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "doctors", schema = "user_management")
@Data
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    private String specialization;
    private String qualification;
    private String licenseNumber;
    private String hospitalName;
    private Integer yearsOfExperience;

    @CreationTimestamp
    private LocalDateTime createdAt;
}