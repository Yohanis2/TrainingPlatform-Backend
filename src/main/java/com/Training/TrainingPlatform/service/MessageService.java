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
        User sender = getUserByEmail(senderEmail);
        User recipient = userRepository.findById(request.getRecipientId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found"));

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

    public List<MessageResponse> getConversation(String currentUserEmail, Long withUserId) {
        User currentUser = getUserByEmail(currentUserEmail);
        userRepository.findById(withUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return messageRepository.findConversation(currentUser.getId(), withUserId)
                .stream()
                .map(MessageResponse::fromEntity)
                .toList();
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
