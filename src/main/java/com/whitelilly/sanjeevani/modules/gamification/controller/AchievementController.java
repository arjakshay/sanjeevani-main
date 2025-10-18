package com.whitelilly.sanjeevani.modules.gamification.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.gamification.model.dto.AchievementDTO;
import com.whitelilly.sanjeevani.modules.gamification.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/garden")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AchievementController {
    private final AchievementService achievementService;

    @GetMapping("/achievements")
    public ResponseEntity<ApiResponse<List<AchievementDTO>>> getAchievements(
            @AuthenticationPrincipal Long userId) {
        List<AchievementDTO> achievements = achievementService.getPatientAchievements(userId);
        return ResponseEntity.ok(ApiResponse.success("Achievements retrieved", achievements));
    }
}