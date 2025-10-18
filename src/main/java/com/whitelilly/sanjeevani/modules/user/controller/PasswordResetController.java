package com.whitelilly.sanjeevani.modules.user.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.user.model.dto.ChangePasswordRequest;
import com.whitelilly.sanjeevani.modules.user.model.dto.PasswordResetConfirmRequest;
import com.whitelilly.sanjeevani.modules.user.model.dto.PasswordResetRequest;
import com.whitelilly.sanjeevani.modules.user.service.PasswordResetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/password")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @PostMapping("/forgot")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody PasswordResetRequest request) {
        passwordResetService.requestPasswordReset(request.getEmail());

        // Always return success for security (don't reveal if email exists)
        return ResponseEntity.ok(ApiResponse.success(
                "If an account with that email exists, a password reset link has been sent"
        ));
    }

    @PostMapping("/reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody PasswordResetConfirmRequest request) {
        passwordResetService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully"));
    }

    @PostMapping("/change")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        passwordResetService.changePassword(userId, request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
    }

    @GetMapping("/validate-token")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(@RequestParam String token) {
        boolean isValid = passwordResetService.validateResetToken(token);
        return ResponseEntity.ok(ApiResponse.success("Token validation result", isValid));
    }
}