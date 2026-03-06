package com.Training.TrainingPlatform.repository;

import com.Training.TrainingPlatform.entity.ConnectionRequest;
import com.Training.TrainingPlatform.entity.ConnectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConnectionRequestRepository extends JpaRepository<ConnectionRequest, Long> {
    List<ConnectionRequest> findBySenderIdOrReceiverIdOrderByCreatedAtDesc(Long senderId, Long receiverId);

    List<ConnectionRequest> findByReceiverIdAndStatusOrderByCreatedAtDesc(Long receiverId, ConnectionStatus status);

    Optional<ConnectionRequest> findBySenderIdAndReceiverId(Long senderId, Long receiverId);
}
