package com.whitelilly.sanjeevani.modules.user.model.dto;

import com.whitelilly.sanjeevani.modules.user.model.entity.FamilyMember;
import lombok.Data;

@Data
public class FamilyMemberDTO {
    private Long id;
    private UserDTO user;
    private FamilyMember.Relationship relationship;
    private Boolean isEmergencyContact;

    public FamilyMemberDTO(FamilyMember familyMember) {
        this.id = familyMember.getId();
        this.user = new UserDTO(familyMember.getUser());
        this.relationship = familyMember.getRelationship();
        this.isEmergencyContact = familyMember.getIsEmergencyContact();
    }
}