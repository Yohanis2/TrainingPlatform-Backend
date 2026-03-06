package com.Training.TrainingPlatform.repository;

import com.Training.TrainingPlatform.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByTrainingIdOrderByCreatedAtDesc(Long trainingId);

    Optional<Review> findByTrainingIdAndUserId(Long trainingId, Long userId);
}
