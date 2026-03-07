package com.Training.TrainingPlatform.controller;

import com.Training.TrainingPlatform.dto.AdminResetPasswordRequest;
import com.Training.TrainingPlatform.dto.RoleUpdateRequest;
import com.Training.TrainingPlatform.dto.UserResponse;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.exception.ResourceNotFoundException;
import com.Training.TrainingPlatform.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream().map(UserResponse::fromEntity).toList();
        return ResponseEntity.ok(users);
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<UserResponse> updateUserRole(@PathVariable Long userId,
                                                       @Valid @RequestBody RoleUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setRole(request.getRole());
        return ResponseEntity.ok(UserResponse.fromEntity(userRepository.save(user)));
    }

    @PatchMapping("/users/{userId}/reset-password")
    public ResponseEntity<UserResponse> resetUserPassword(@PathVariable Long userId,
                                                          @Valid @RequestBody AdminResetPasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        return ResponseEntity.ok(UserResponse.fromEntity(userRepository.save(user)));
    }
}
