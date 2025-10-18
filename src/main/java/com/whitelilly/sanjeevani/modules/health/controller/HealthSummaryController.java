package com.whitelilly.sanjeevani.modules.health.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.health.model.dto.HealthSummaryDTO;
import com.whitelilly.sanjeevani.modules.health.service.HealthSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health-summary")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class HealthSummaryController {
    private final HealthSummaryService healthSummaryService;

    @GetMapping
    public ResponseEntity<ApiResponse<HealthSummaryDTO>> getHealthSummary(
            @AuthenticationPrincipal Long userId) {
        HealthSummaryDTO summary = healthSummaryService.getHealthSummary(userId);
        return ResponseEntity.ok(ApiResponse.success("Health summary retrieved", summary));
    }
}