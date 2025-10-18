package com.whitelilly.sanjeevani.modules.user.model.dto;


import com.whitelilly.sanjeevani.modules.health.model.entity.ChronicCondition;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import lombok.Data;

@Data
public class PatientDTO {
    private Long id;
    private String uuid;
    private UserDTO user;
    private String bloodGroup;
    private String knownAllergies;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private Integer age;
    private String gender;
    private ChronicCondition chronicCondition;
    private Double height;
    private Double weight;

    public PatientDTO(Patient patient) {
        this.id = patient.getId();
        this.uuid = patient.getUuid();
        this.user = new UserDTO(patient.getUser());
        this.bloodGroup = patient.getBloodGroup();
        this.knownAllergies = patient.getKnownAllergies();
        this.emergencyContactName = patient.getEmergencyContactName();
        this.emergencyContactPhone = patient.getEmergencyContactPhone();
        this.age = patient.getAge();
        this.gender = patient.getGender();
        this.chronicCondition = patient.getChronicCondition();
        this.height = patient.getHeight();
        this.weight = patient.getWeight();
    }
}