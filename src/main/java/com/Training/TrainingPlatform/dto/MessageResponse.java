package com.Training.TrainingPlatform.dto;

import com.Training.TrainingPlatform.entity.Message;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MessageResponse {
    private Long id;
    private UserResponse sender;
    private UserResponse recipient;
    private String content;
    private LocalDateTime sentAt;

    public static MessageResponse fromEntity(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .sender(UserResponse.fromEntity(message.getSender()))
                .recipient(UserResponse.fromEntity(message.getRecipient()))
                .content(message.getContent())
                .sentAt(message.getSentAt())
                .build();
    }
}
