package com.whitelilly.sanjeevani.modules.user.model.dto;

import com.whitelilly.sanjeevani.modules.user.model.entity.Doctor;
import lombok.Data;

@Data
public class DoctorDTO {
    private Long id;
    private UserDTO user;
    private String specialization;
    private String qualification;
    private String licenseNumber;
    private String hospitalName;
    private Integer yearsOfExperience;

    public DoctorDTO(Doctor doctor) {
        this.id = doctor.getId();
        this.user = new UserDTO(doctor.getUser());
        this.specialization = doctor.getSpecialization();
        this.qualification = doctor.getQualification();
        this.licenseNumber = doctor.getLicenseNumber();
        this.hospitalName = doctor.getHospitalName();
        this.yearsOfExperience = doctor.getYearsOfExperience();
    }
}