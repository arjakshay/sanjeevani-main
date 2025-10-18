package com.whitelilly.sanjeevani.modules.user.service;


import com.whitelilly.sanjeevani.common.exceptions.BusinessException;
import com.whitelilly.sanjeevani.modules.user.model.dto.AddFamilyMemberRequest;
import com.whitelilly.sanjeevani.modules.user.model.dto.FamilyMemberDTO;
import com.whitelilly.sanjeevani.modules.user.model.entity.FamilyMember;
import com.whitelilly.sanjeevani.modules.user.model.entity.User;
import com.whitelilly.sanjeevani.modules.user.repository.FamilyMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FamilyService {
    private final FamilyMemberRepository familyMemberRepository;
    private final UserService userService;
    private final PatientService patientService;

    @Transactional
    public FamilyMemberDTO addFamilyMember(Long patientId, AddFamilyMemberRequest request) {
        // Get the patient
        var patient = patientService.findById(patientId);

        // Check if family member user exists, if not create one
        User familyUser;
        if (userService.existsByEmail(request.getEmail())) {
            familyUser = userService.findByEmail(request.getEmail());
        } else {
            // Create new user for family member
            familyUser = new User();
            familyUser.setEmail(request.getEmail());
            familyUser.setName(request.getName());
            familyUser.setPhoneNumber(request.getPhoneNumber());
            familyUser.setRole(User.UserRole.FAMILY_MEMBER);
            familyUser.setPassword("default123"); // Set a default password
            familyUser = userService.save(familyUser);
        }

        // Check if already added as family member
        boolean alreadyExists = familyMemberRepository.existsByPatientAndUser(patient, familyUser);
        if (alreadyExists) {
            throw new BusinessException("This user is already added as a family member");
        }

        // Create family member relationship
        FamilyMember familyMember = new FamilyMember();
        familyMember.setPatient(patient);
        familyMember.setUser(familyUser);
        familyMember.setRelationship(request.getRelationship());
        familyMember.setIsEmergencyContact(request.getIsEmergencyContact());

        FamilyMember saved = familyMemberRepository.save(familyMember);
        return new FamilyMemberDTO(saved);
    }

    public List<FamilyMemberDTO> getFamilyMembers(Long patientId) {
        var patient = patientService.findById(patientId);
        List<FamilyMember> familyMembers = familyMemberRepository.findByPatient(patient);
        return familyMembers.stream()
                .map(FamilyMemberDTO::new)
                .collect(Collectors.toList());
    }
}
