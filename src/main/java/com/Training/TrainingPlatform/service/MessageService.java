package com.Training.TrainingPlatform.service;

import com.Training.TrainingPlatform.dto.MessageRequest;
import com.Training.TrainingPlatform.dto.MessageResponse;
import com.Training.TrainingPlatform.entity.Message;
import com.Training.TrainingPlatform.entity.NotificationType;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.exception.BadRequestException;
import com.Training.TrainingPlatform.exception.ResourceNotFoundException;
import com.Training.TrainingPlatform.repository.MessageRepository;
import com.Training.TrainingPlatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public MessageResponse sendMessage(String senderEmail, MessageRequest request) {
        User sender = getUserByEmail(normalizeEmail(senderEmail));
        User recipient = getUserByEmail(normalizeEmail(request.getRecipientEmail()));

        if (sender.getId().equals(recipient.getId())) {
            throw new BadRequestException("You cannot send a message to yourself");
        }

        Message message = Message.builder()
                .sender(sender)
                .recipient(recipient)
                .content(request.getContent())
                .sentAt(LocalDateTime.now())
                .build();

        Message savedMessage = messageRepository.save(message);

        notificationService.createNotification(recipient.getId(), NotificationType.MESSAGE,
                "New message", "You received a new message from " + sender.getName());

        return MessageResponse.fromEntity(savedMessage);
    }

    public List<MessageResponse> getConversation(String currentUserEmail, String withUserEmail) {
        User currentUser = getUserByEmail(normalizeEmail(currentUserEmail));
        User withUser = getUserByEmail(normalizeEmail(withUserEmail));

        return messageRepository.findConversation(currentUser.getId(), withUser.getId())
                .stream()
                .map(MessageResponse::fromEntity)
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
