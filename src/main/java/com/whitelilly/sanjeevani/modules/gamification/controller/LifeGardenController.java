package com.whitelilly.sanjeevani.modules.gamification.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.gamification.model.dto.LifeGardenStateDTO;
import com.whitelilly.sanjeevani.modules.gamification.service.GamificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/garden")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class LifeGardenController {
    private final GamificationService gamificationService;

    @GetMapping("/state")
    public ResponseEntity<ApiResponse<LifeGardenStateDTO>> getGardenState(
            @AuthenticationPrincipal Long userId) {
        LifeGardenStateDTO gardenState = gamificationService.getGardenState(userId);
        return ResponseEntity.ok(ApiResponse.success("Garden state retrieved", gardenState));
    }

    @GetMapping("/progress")
    public ResponseEntity<ApiResponse<Object>> getProgress(
            @AuthenticationPrincipal Long userId) {
        int streak = gamificationService.getCurrentStreak(userId);
        int points = gamificationService.getTotalPoints(userId);

        var progress = new Object() {
            public final int currentStreak = streak;
            public final int totalPoints = points;
            public final int level = Math.min(10, (points / 100) + 1);
        };

        return ResponseEntity.ok(ApiResponse.success("Progress retrieved", progress));
    }
}