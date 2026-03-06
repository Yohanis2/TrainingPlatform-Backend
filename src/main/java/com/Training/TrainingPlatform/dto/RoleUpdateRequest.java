package com.Training.TrainingPlatform.dto;

import com.Training.TrainingPlatform.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleUpdateRequest {

    @NotNull
    private Role role;
}
