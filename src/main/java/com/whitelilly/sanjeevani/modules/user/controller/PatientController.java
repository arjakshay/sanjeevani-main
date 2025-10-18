package com.whitelilly.sanjeevani.modules.user.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.user.model.dto.PatientDTO;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PatientController {
    private final PatientService patientService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<PatientDTO>> getProfile(@AuthenticationPrincipal Long userId) {
        PatientDTO patient = patientService.getPatientProfile(userId);
        return ResponseEntity.ok(ApiResponse.success("Patient profile retrieved", patient));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<PatientDTO>> updateProfile(
            @AuthenticationPrincipal Long userId,
            @RequestBody Patient updatedPatient) {
        PatientDTO patient = patientService.updatePatientProfile(userId, updatedPatient);
        return ResponseEntity.ok(ApiResponse.success("Patient profile updated", patient));
    }

    @GetMapping("/{patientId}")
    public ResponseEntity<ApiResponse<PatientDTO>> getPatientById(@PathVariable Long patientId) {
        PatientDTO patient = patientService.getPatientProfile(patientId);
        return ResponseEntity.ok(ApiResponse.success("Patient retrieved", patient));
    }
}