package com.Training.TrainingPlatform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessageRequest {

    @Email
    @NotBlank
    private String recipientEmail;

    @NotBlank
    private String content;
}
