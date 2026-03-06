package com.Training.TrainingPlatform.controller;

import com.Training.TrainingPlatform.dto.ReviewCreateRequest;
import com.Training.TrainingPlatform.dto.ReviewResponse;
import com.Training.TrainingPlatform.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trainings/{trainingId}/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ReviewResponse> createOrUpdateReview(@PathVariable Long trainingId,
                                                               @Valid @RequestBody ReviewCreateRequest request,
                                                               Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createOrUpdateReview(trainingId, request, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponse>> getReviews(@PathVariable Long trainingId) {
        return ResponseEntity.ok(reviewService.getReviewsByTraining(trainingId));
    }
}
