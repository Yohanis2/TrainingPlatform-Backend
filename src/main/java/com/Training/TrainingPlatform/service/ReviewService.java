package com.Training.TrainingPlatform.service;

import com.Training.TrainingPlatform.dto.ReviewCreateRequest;
import com.Training.TrainingPlatform.dto.ReviewResponse;
import com.Training.TrainingPlatform.entity.NotificationType;
import com.Training.TrainingPlatform.entity.Review;
import com.Training.TrainingPlatform.entity.Training;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.exception.BadRequestException;
import com.Training.TrainingPlatform.exception.ResourceNotFoundException;
import com.Training.TrainingPlatform.repository.ReviewRepository;
import com.Training.TrainingPlatform.repository.TrainingRepository;
import com.Training.TrainingPlatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final TrainingRepository trainingRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReviewResponse createOrUpdateReview(Long trainingId, ReviewCreateRequest request, String userEmail) {
        User user = getUserByEmail(userEmail);
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new ResourceNotFoundException("Training not found"));

        if (!training.getParticipants().contains(user)) {
            throw new BadRequestException("Only enrolled users can review this training");
        }

        Review review = reviewRepository.findByTrainingIdAndUserId(trainingId, user.getId())
                .orElse(Review.builder()
                        .training(training)
                        .user(user)
                        .createdAt(LocalDateTime.now())
                        .build());

        review.setRating(request.getRating());
        review.setComment(request.getComment());

        Review saved = reviewRepository.save(review);

        notificationService.createNotification(training.getTrainer().getId(), NotificationType.REVIEW,
                "New/updated review", user.getName() + " reviewed your training: " + training.getTitle());

        return ReviewResponse.fromEntity(saved);
    }

    public List<ReviewResponse> getReviewsByTraining(Long trainingId) {
        trainingRepository.findById(trainingId)
                .orElseThrow(() -> new ResourceNotFoundException("Training not found"));

        return reviewRepository.findByTrainingIdOrderByCreatedAtDesc(trainingId)
                .stream()
                .map(ReviewResponse::fromEntity)
                .toList();
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
