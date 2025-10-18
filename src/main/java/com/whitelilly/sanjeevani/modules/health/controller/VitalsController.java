// modules/health/controller/VitalsController.java
package com.whitelilly.sanjeevani.modules.health.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.health.model.dto.BloodPressureRequest;
import com.whitelilly.sanjeevani.modules.health.model.dto.BloodSugarRequest;
import com.whitelilly.sanjeevani.modules.health.model.dto.VitalsDTO;
import com.whitelilly.sanjeevani.modules.health.service.VitalsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vitals")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class VitalsController {
    private final VitalsService vitalsService;

    @PostMapping("/blood-sugar")
    public ResponseEntity<ApiResponse<VitalsDTO>> logBloodSugar(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody BloodSugarRequest request) {
        VitalsDTO result = vitalsService.logBloodSugar(
                userId,
                request.getBloodSugar(),
                request.getMeasurementType(),
                request.getNotes()
        );
        return ResponseEntity.ok(ApiResponse.success("Blood sugar logged successfully", result));
    }

    @PostMapping("/blood-pressure")
    public ResponseEntity<ApiResponse<VitalsDTO>> logBloodPressure(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody BloodPressureRequest request) {
        VitalsDTO result = vitalsService.logBloodPressure(
                userId,
                request.getSystolic(),
                request.getDiastolic(),
                request.getPulse(),
                request.getNotes()
        );
        return ResponseEntity.ok(ApiResponse.success("Blood pressure logged successfully", result));
    }

    @GetMapping("/patient")
    public ResponseEntity<ApiResponse<List<VitalsDTO>>> getPatientVitals(
            @AuthenticationPrincipal Long userId) {
        List<VitalsDTO> vitals = vitalsService.getPatientVitals(userId);
        return ResponseEntity.ok(ApiResponse.success("Vitals retrieved", vitals));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<VitalsDTO>>> getRecentVitals(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "7") int days) {
        List<VitalsDTO> vitals = vitalsService.getRecentVitals(userId, days);
        return ResponseEntity.ok(ApiResponse.success("Recent vitals retrieved", vitals));
    }
}