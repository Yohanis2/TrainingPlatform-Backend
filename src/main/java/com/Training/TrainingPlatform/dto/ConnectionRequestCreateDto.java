package com.Training.TrainingPlatform.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectionRequestCreateDto {

    @NotNull
    private Long receiverId;
}
