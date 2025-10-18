package com.whitelilly.sanjeevani.modules.user.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.user.model.dto.DoctorDTO;
import com.whitelilly.sanjeevani.modules.user.model.entity.Doctor;
import com.whitelilly.sanjeevani.modules.user.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class DoctorController {
    private final DoctorService doctorService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<DoctorDTO>> getProfile(@AuthenticationPrincipal Long userId) {
        DoctorDTO doctor = doctorService.getDoctorProfile(userId);
        return ResponseEntity.ok(ApiResponse.success("Doctor profile retrieved", doctor));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<DoctorDTO>> updateProfile(
            @AuthenticationPrincipal Long userId,
            @RequestBody Doctor updatedDoctor) {
        DoctorDTO doctor = doctorService.updateDoctorProfile(userId, updatedDoctor);
        return ResponseEntity.ok(ApiResponse.success("Doctor profile updated", doctor));
    }
}