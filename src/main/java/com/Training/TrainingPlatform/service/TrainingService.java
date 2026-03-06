package com.Training.TrainingPlatform.service;

import com.Training.TrainingPlatform.dto.TrainingCreateRequest;
import com.Training.TrainingPlatform.dto.TrainingResponse;
import com.Training.TrainingPlatform.entity.Category;
import com.Training.TrainingPlatform.entity.NotificationType;
import com.Training.TrainingPlatform.entity.Role;
import com.Training.TrainingPlatform.entity.Training;
import com.Training.TrainingPlatform.entity.TrainingLevel;
import com.Training.TrainingPlatform.entity.TrainingStatus;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.exception.BadRequestException;
import com.Training.TrainingPlatform.exception.ResourceNotFoundException;
import com.Training.TrainingPlatform.repository.TrainingRepository;
import com.Training.TrainingPlatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final UserRepository userRepository;
    private final CategoryService categoryService;
    private final NotificationService notificationService;

    public TrainingResponse createTraining(TrainingCreateRequest request, String trainerEmail) {
        User trainer = getUserByEmail(trainerEmail);
        if (trainer.getRole() != Role.ROLE_ADMIN && trainer.getRole() != Role.ROLE_TRAINER) {
            throw new AccessDeniedException("Only trainers or admins can create trainings");
        }

        Category category = categoryService.getById(request.getCategoryId());

        if (request.getEndDate() != null && request.getStartDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        Training training = Training.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(category)
                .level(request.getLevel())
                .price(request.getPrice())
                .capacity(request.getCapacity())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(TrainingStatus.OPEN)
                .trainer(trainer)
                .createdAt(LocalDateTime.now())
                .build();

        return TrainingResponse.fromEntity(trainingRepository.save(training));
    }

    public Page<TrainingResponse> getAllTrainings(int page, int size, String title, Long categoryId,
                                                  TrainingLevel level, TrainingStatus status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Training> spec = (root, query, cb) -> cb.conjunction();

        if (title != null && !title.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")),
                    "%" + title.toLowerCase() + "%"));
        }

        if (categoryId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        }

        if (level != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("level"), level));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        return trainingRepository.findAll(spec, pageable).map(TrainingResponse::fromEntity);
    }

    public TrainingResponse getTraining(Long trainingId) {
        return TrainingResponse.fromEntity(getTrainingEntity(trainingId));
    }

    public List<TrainingResponse> getCreatedTrainings(String trainerEmail) {
        User trainer = getUserByEmail(trainerEmail);
        return trainingRepository.findByTrainerId(trainer.getId()).stream()
                .map(TrainingResponse::fromEntity)
                .toList();
    }

    public List<TrainingResponse> getEnrolledTrainings(String userEmail) {
        User user = getUserByEmail(userEmail);
        return trainingRepository.findByParticipantsId(user.getId()).stream()
                .map(TrainingResponse::fromEntity)
                .toList();
    }

    public TrainingResponse enrollInTraining(Long trainingId, String userEmail) {
        User user = getUserByEmail(userEmail);
        Training training = getTrainingEntity(trainingId);

        if (training.getTrainer().getId().equals(user.getId())) {
            throw new BadRequestException("Trainer cannot enroll in own training");
        }

        if (training.getParticipants().contains(user)) {
            throw new BadRequestException("Already enrolled in this training");
        }

        if (training.getStatus() != TrainingStatus.OPEN) {
            throw new BadRequestException("Training is not open for enrollment");
        }

        if (training.getParticipants().size() >= training.getCapacity()) {
            training.setStatus(TrainingStatus.FULL);
            trainingRepository.save(training);
            throw new BadRequestException("Training is already full");
        }

        training.getParticipants().add(user);
        if (training.getParticipants().size() >= training.getCapacity()) {
            training.setStatus(TrainingStatus.FULL);
        }

        Training saved = trainingRepository.save(training);

        notificationService.createNotification(training.getTrainer().getId(), NotificationType.TRAINING,
                "New enrollment", user.getName() + " enrolled in your training: " + training.getTitle());

        return TrainingResponse.fromEntity(saved);
    }

    public TrainingResponse unenrollFromTraining(Long trainingId, String userEmail) {
        User user = getUserByEmail(userEmail);
        Training training = getTrainingEntity(trainingId);

        if (!training.getParticipants().contains(user)) {
            throw new BadRequestException("You are not enrolled in this training");
        }

        training.getParticipants().remove(user);
        if (training.getStatus() == TrainingStatus.FULL) {
            training.setStatus(TrainingStatus.OPEN);
        }

        return TrainingResponse.fromEntity(trainingRepository.save(training));
    }

    public void deleteTraining(Long trainingId, String userEmail) {
        User requester = getUserByEmail(userEmail);
        Training training = getTrainingEntity(trainingId);

        boolean isOwner = training.getTrainer().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == Role.ROLE_ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to delete this training");
        }

        trainingRepository.delete(training);
    }

    private Training getTrainingEntity(Long trainingId) {
        return trainingRepository.findById(trainingId)
                .orElseThrow(() -> new ResourceNotFoundException("Training not found with id: " + trainingId));
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
