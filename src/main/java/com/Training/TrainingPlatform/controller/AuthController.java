package com.Training.TrainingPlatform.controller;

import com.Training.TrainingPlatform.dto.ApiMessageResponse;
import com.Training.TrainingPlatform.dto.AuthRequest;
import com.Training.TrainingPlatform.dto.AuthResponse;
import com.Training.TrainingPlatform.dto.ForgotPasswordRequest;
import com.Training.TrainingPlatform.dto.ForgotPasswordResponse;
import com.Training.TrainingPlatform.dto.RegisterRequest;
import com.Training.TrainingPlatform.dto.ResetPasswordRequest;
import com.Training.TrainingPlatform.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        String resetToken = authService.forgotPassword(request);
        return ResponseEntity.ok(new ForgotPasswordResponse(
                "If the email is registered, reset instructions were generated.",
                resetToken
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiMessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(new ApiMessageResponse("Password reset successful."));
    }
}
