package com.Training.TrainingPlatform.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConnectionRespondRequest {

    @NotNull
    private Boolean accept;
}
