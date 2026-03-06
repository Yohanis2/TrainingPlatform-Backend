package com.Training.TrainingPlatform.dto;

import com.Training.TrainingPlatform.entity.Training;
import com.Training.TrainingPlatform.entity.TrainingLevel;
import com.Training.TrainingPlatform.entity.TrainingStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Builder
public class TrainingResponse {
    private Long id;
    private String title;
    private String description;
    private CategoryResponse category;
    private TrainingLevel level;
    private BigDecimal price;
    private Integer capacity;
    private Integer enrolledCount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private TrainingStatus status;
    private LocalDateTime createdAt;
    private UserResponse trainer;
    private Set<UserResponse> participants;

    public static TrainingResponse fromEntity(Training training) {
        return TrainingResponse.builder()
                .id(training.getId())
                .title(training.getTitle())
                .description(training.getDescription())
                .category(training.getCategory() != null ? CategoryResponse.fromEntity(training.getCategory()) : null)
                .level(training.getLevel())
                .price(training.getPrice())
                .capacity(training.getCapacity())
                .enrolledCount(training.getParticipants().size())
                .startDate(training.getStartDate())
                .endDate(training.getEndDate())
                .status(training.getStatus())
                .createdAt(training.getCreatedAt())
                .trainer(UserResponse.fromEntity(training.getTrainer()))
                .participants(training.getParticipants().stream()
                        .map(UserResponse::fromEntity)
                        .collect(Collectors.toSet()))
                .build();
    }
}
