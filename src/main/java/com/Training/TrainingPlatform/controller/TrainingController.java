package com.Training.TrainingPlatform.controller;

import com.Training.TrainingPlatform.dto.TrainingCreateRequest;
import com.Training.TrainingPlatform.dto.TrainingResponse;
import com.Training.TrainingPlatform.entity.TrainingLevel;
import com.Training.TrainingPlatform.entity.TrainingStatus;
import com.Training.TrainingPlatform.service.TrainingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trainings")
@RequiredArgsConstructor
public class TrainingController {

    private final TrainingService trainingService;

    @PostMapping
    public ResponseEntity<TrainingResponse> createTraining(@Valid @RequestBody TrainingCreateRequest request,
                                                           Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trainingService.createTraining(request, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<Page<TrainingResponse>> getAllTrainings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) TrainingLevel level,
            @RequestParam(required = false) TrainingStatus status
    ) {
        return ResponseEntity.ok(trainingService.getAllTrainings(page, size, title, categoryId, level, status));
    }

    @GetMapping("/{trainingId}")
    public ResponseEntity<TrainingResponse> getTraining(@PathVariable Long trainingId) {
        return ResponseEntity.ok(trainingService.getTraining(trainingId));
    }

    @GetMapping("/created")
    public ResponseEntity<List<TrainingResponse>> getCreatedTrainings(Authentication authentication) {
        return ResponseEntity.ok(trainingService.getCreatedTrainings(authentication.getName()));
    }

    @GetMapping("/enrolled")
    public ResponseEntity<List<TrainingResponse>> getEnrolledTrainings(Authentication authentication) {
        return ResponseEntity.ok(trainingService.getEnrolledTrainings(authentication.getName()));
    }

    @PostMapping("/{trainingId}/enroll")
    public ResponseEntity<TrainingResponse> enroll(@PathVariable Long trainingId, Authentication authentication) {
        return ResponseEntity.ok(trainingService.enrollInTraining(trainingId, authentication.getName()));
    }

    @PostMapping("/{trainingId}/unenroll")
    public ResponseEntity<TrainingResponse> unenroll(@PathVariable Long trainingId, Authentication authentication) {
        return ResponseEntity.ok(trainingService.unenrollFromTraining(trainingId, authentication.getName()));
    }

    @DeleteMapping("/{trainingId}")
    public ResponseEntity<Void> deleteTraining(@PathVariable Long trainingId, Authentication authentication) {
        trainingService.deleteTraining(trainingId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
