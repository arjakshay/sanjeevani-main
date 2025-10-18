package com.whitelilly.sanjeevani.modules.user.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.user.model.dto.AddFamilyMemberRequest;
import com.whitelilly.sanjeevani.modules.user.model.dto.FamilyMemberDTO;
import com.whitelilly.sanjeevani.modules.user.service.FamilyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients/family")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class FamilyController {
    private final FamilyService familyService;

    @PostMapping
    public ResponseEntity<ApiResponse<FamilyMemberDTO>> addFamilyMember(
            @AuthenticationPrincipal Long userId,
            @RequestBody AddFamilyMemberRequest request) {
        FamilyMemberDTO result = familyService.addFamilyMember(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Family member added", result));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FamilyMemberDTO>>> getFamilyMembers(
            @AuthenticationPrincipal Long userId) {
        List<FamilyMemberDTO> family = familyService.getFamilyMembers(userId);
        return ResponseEntity.ok(ApiResponse.success("Family members retrieved", family));
    }
}