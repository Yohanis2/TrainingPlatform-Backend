package com.Training.TrainingPlatform.dto;

import com.Training.TrainingPlatform.entity.ConnectionRequest;
import com.Training.TrainingPlatform.entity.ConnectionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ConnectionResponse {
    private Long id;
    private UserResponse sender;
    private UserResponse receiver;
    private ConnectionStatus status;
    private LocalDateTime createdAt;

    public static ConnectionResponse fromEntity(ConnectionRequest request) {
        return ConnectionResponse.builder()
                .id(request.getId())
                .sender(UserResponse.fromEntity(request.getSender()))
                .receiver(UserResponse.fromEntity(request.getReceiver()))
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .build();
    }
}
