package com.whitelilly.sanjeevani.modules.user.controller;

import com.whitelilly.sanjeevani.common.response.ApiResponse;
import com.whitelilly.sanjeevani.modules.user.model.dto.LoginRequest;
import com.whitelilly.sanjeevani.modules.user.model.dto.LoginResponse;
import com.whitelilly.sanjeevani.modules.user.model.dto.RegisterRequest;
import com.whitelilly.sanjeevani.modules.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> testConnection() {
        try {
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Sanjeevani Backend is running!");
            response.put("timestamp", new Date().toString());
            response.put("version", "1.0.0");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Test endpoint error: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<LoginResponse>> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // In JWT, logout is handled client-side by deleting the token
        return ResponseEntity.ok(ApiResponse.success("Logout successful", null));
    }
}