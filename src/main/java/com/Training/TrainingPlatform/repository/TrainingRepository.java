package com.Training.TrainingPlatform.repository;

import com.Training.TrainingPlatform.entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface TrainingRepository extends JpaRepository<Training, Long>, JpaSpecificationExecutor<Training> {
    List<Training> findByTrainerId(Long trainerId);
    List<Training> findByParticipantsId(Long participantId);
}
