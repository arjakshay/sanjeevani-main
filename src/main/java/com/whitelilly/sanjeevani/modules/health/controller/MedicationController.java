// modules/health/controller/MedicationController.java
package com.whitelilly.sanjeevani.modules.health.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.health.model.dto.CreateMedicationRequest;
import com.whitelilly.sanjeevani.modules.health.model.dto.MedicationDTO;
import com.whitelilly.sanjeevani.modules.health.model.dto.TodaysMedicationDTO;
import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import com.whitelilly.sanjeevani.modules.health.service.MedicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medications")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class MedicationController {
    private final MedicationService medicationService;

    @PostMapping
    public ResponseEntity<ApiResponse<MedicationDTO>> addMedication(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CreateMedicationRequest request) {
        MedicationDTO result = medicationService.addMedication(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Medication added successfully", result));
    }

    @GetMapping("/patient")
    public ResponseEntity<ApiResponse<List<MedicationDTO>>> getPatientMedications(
            @AuthenticationPrincipal Long userId) {
        List<MedicationDTO> medications = medicationService.getPatientMedications(userId);
        return ResponseEntity.ok(ApiResponse.success("Medications retrieved", medications));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<MedicationDTO>>> getActiveMedications(
            @AuthenticationPrincipal Long userId) {
        List<MedicationDTO> medications = medicationService.getActiveMedications(userId);
        return ResponseEntity.ok(ApiResponse.success("Active medications retrieved", medications));
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<TodaysMedicationDTO>>> getTodaysMedications(
            @AuthenticationPrincipal Long userId) {
        List<TodaysMedicationDTO> medications = medicationService.getTodaysMedications(userId);
        return ResponseEntity.ok(ApiResponse.success("Today's medications retrieved", medications));
    }

    @PutMapping("/{medicationId}")
    public ResponseEntity<ApiResponse<MedicationDTO>> updateMedication(
            @PathVariable Long medicationId,
            @RequestBody Medication medication) {
        MedicationDTO result = medicationService.updateMedication(medicationId, medication);
        return ResponseEntity.ok(ApiResponse.success("Medication updated successfully", result));
    }

    @DeleteMapping("/{medicationId}")
    public ResponseEntity<ApiResponse<Void>> deleteMedication(@PathVariable Long medicationId) {
        medicationService.deleteMedication(medicationId);
        return ResponseEntity.ok(ApiResponse.success("Medication deleted successfully"));
    }

    @PostMapping("/{medicationId}/take")
    public ResponseEntity<ApiResponse<TodaysMedicationDTO>> markAsTaken(@PathVariable Long medicationId) {
        TodaysMedicationDTO result = medicationService.markMedicationAsTaken(medicationId);
        return ResponseEntity.ok(ApiResponse.success("Medication marked as taken", result));
    }

    @PostMapping("/{medicationId}/untake")
    public ResponseEntity<ApiResponse<TodaysMedicationDTO>> markAsNotTaken(@PathVariable Long medicationId) {
        TodaysMedicationDTO result = medicationService.markMedicationAsNotTaken(medicationId);
        return ResponseEntity.ok(ApiResponse.success("Medication marked as not taken", result));
    }

    @PostMapping("/{medicationId}/reminders/toggle")
    public ResponseEntity<ApiResponse<Void>> toggleReminders(
            @PathVariable Long medicationId,
            @RequestParam boolean enabled) {
        medicationService.toggleReminders(medicationId, enabled);
        String message = enabled ? "Reminders enabled" : "Reminders disabled";
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    @PutMapping("/{medicationId}/reminder-settings")
    public ResponseEntity<ApiResponse<MedicationDTO>> updateReminderSettings(
            @PathVariable Long medicationId,
            @RequestParam boolean remindersEnabled,
            @RequestParam int reminderMinutesBefore,
            @RequestParam Medication.ReminderChannel reminderChannel) {
        MedicationDTO result = medicationService.updateReminderSettings(
                medicationId, remindersEnabled, reminderMinutesBefore, reminderChannel);
        return ResponseEntity.ok(ApiResponse.success("Reminder settings updated", result));
    }
}