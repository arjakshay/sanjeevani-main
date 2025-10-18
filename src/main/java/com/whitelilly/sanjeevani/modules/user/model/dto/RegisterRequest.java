package com.whitelilly.sanjeevani.modules.user.model.dto;

import com.whitelilly.sanjeevani.modules.health.model.entity.ChronicCondition;
import com.whitelilly.sanjeevani.modules.user.model.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Name is required")
    private String name;

    private String phoneNumber;

    private User.UserRole role; // Remove @NotBlank for enum

    // Patient specific fields
    private String bloodGroup;
    private String knownAllergies;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private Integer age;
    private String gender;
    private ChronicCondition chronicCondition; // Fixed: Now uses enum
    private Double height;
    private Double weight;

    // Doctor specific fields
    private String specialization;
    private String qualification;
    private String licenseNumber;
    private String hospitalName;
    private Integer yearsOfExperience;
}