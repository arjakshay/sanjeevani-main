package com.whitelilly.sanjeevani.modules.user.model.entity;

import com.whitelilly.sanjeevani.modules.health.model.entity.ChronicCondition;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "patients", schema = "user_management")
@Data
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String uuid; // For external references

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Embedded
    private DemographicData demographicData;

    private String bloodGroup;

    @Column(length = 1000)
    private String knownAllergies;

    private String emergencyContactName;
    private String emergencyContactPhone;

    private Integer age;
    private String gender;

    @Enumerated(EnumType.STRING)
    private ChronicCondition chronicCondition;

    private Double height; // in cm
    private Double weight; // in kg

    @CreationTimestamp
    private LocalDateTime createdAt;

    public String getDemographicGroup() {
        return demographicData != null ? demographicData.getDemographicGroup() : "UNKNOWN";
    }
}
