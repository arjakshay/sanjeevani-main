package com.whitelilly.sanjeevani.modules.user.model.dto;

import com.whitelilly.sanjeevani.modules.user.model.entity.FamilyMember;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddFamilyMemberRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Name is required")
    private String name;

    private String phoneNumber;

    @NotNull(message = "Relationship is required")
    private FamilyMember.Relationship relationship;

    private Boolean isEmergencyContact = false;
}