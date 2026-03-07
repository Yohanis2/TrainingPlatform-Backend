package com.Training.TrainingPlatform.service;

import com.Training.TrainingPlatform.dto.ConnectionRequestCreateDto;
import com.Training.TrainingPlatform.dto.ConnectionResponse;
import com.Training.TrainingPlatform.entity.ConnectionRequest;
import com.Training.TrainingPlatform.entity.ConnectionStatus;
import com.Training.TrainingPlatform.entity.NotificationType;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.exception.BadRequestException;
import com.Training.TrainingPlatform.exception.ResourceNotFoundException;
import com.Training.TrainingPlatform.repository.ConnectionRequestRepository;
import com.Training.TrainingPlatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConnectionService {

    private final ConnectionRequestRepository connectionRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ConnectionResponse sendRequest(String senderEmail, ConnectionRequestCreateDto requestDto) {
        User sender = getUserByEmail(normalizeEmail(senderEmail));
        User receiver = getUserByEmail(normalizeEmail(requestDto.getReceiverEmail()));

        if (sender.getId().equals(receiver.getId())) {
            throw new BadRequestException("You cannot connect with yourself");
        }

        if (connectionRequestRepository.findBySenderIdAndReceiverId(sender.getId(), receiver.getId()).isPresent()
                || connectionRequestRepository.findBySenderIdAndReceiverId(receiver.getId(), sender.getId()).isPresent()) {
            throw new BadRequestException("Connection request already exists between these users");
        }

        ConnectionRequest request = ConnectionRequest.builder()
                .sender(sender)
                .receiver(receiver)
                .status(ConnectionStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        ConnectionRequest saved = connectionRequestRepository.save(request);
        notificationService.createNotification(receiver.getId(), NotificationType.CONNECTION,
                "New connection request", sender.getName() + " sent you a connection request");

        return ConnectionResponse.fromEntity(saved);
    }

    public ConnectionResponse respondToRequest(Long requestId, boolean accept, String userEmail) {
        User currentUser = getUserByEmail(normalizeEmail(userEmail));
        ConnectionRequest request = connectionRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Connection request not found"));

        if (!request.getReceiver().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Only receiver can respond to this request");
        }

        if (request.getStatus() != ConnectionStatus.PENDING) {
            throw new BadRequestException("This request was already processed");
        }

        request.setStatus(accept ? ConnectionStatus.ACCEPTED : ConnectionStatus.REJECTED);
        ConnectionRequest updated = connectionRequestRepository.save(request);

        String action = accept ? "accepted" : "rejected";
        notificationService.createNotification(request.getSender().getId(), NotificationType.CONNECTION,
                "Connection request updated", currentUser.getName() + " " + action + " your request");

        return ConnectionResponse.fromEntity(updated);
    }

    public List<ConnectionResponse> myConnections(String userEmail) {
        User currentUser = getUserByEmail(normalizeEmail(userEmail));
        return connectionRequestRepository
                .findBySenderIdOrReceiverIdOrderByCreatedAtDesc(currentUser.getId(), currentUser.getId())
                .stream()
                .map(ConnectionResponse::fromEntity)
                .toList();
    }

    public List<ConnectionResponse> myPendingRequests(String userEmail) {
        User currentUser = getUserByEmail(normalizeEmail(userEmail));
        return connectionRequestRepository.findByReceiverIdAndStatusOrderByCreatedAtDesc(
                        currentUser.getId(), ConnectionStatus.PENDING)
                .stream()
                .map(ConnectionResponse::fromEntity)
                .toList();
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
