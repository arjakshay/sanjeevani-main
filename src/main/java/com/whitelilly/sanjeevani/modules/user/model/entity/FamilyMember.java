package com.whitelilly.sanjeevani.modules.user.model.entity;



import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "family_members", schema = "user_management")
@Data
public class FamilyMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private Relationship relationship;

    private Boolean isEmergencyContact = false;

    public enum Relationship {
        SPOUSE, SON, DAUGHTER, FATHER, MOTHER, BROTHER, SISTER, GUARDIAN
    }
}
