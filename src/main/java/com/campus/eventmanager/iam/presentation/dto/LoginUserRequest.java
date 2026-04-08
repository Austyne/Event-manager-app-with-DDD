package com.campus.eventmanager.iam.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record LoginUserRequest(
        @NotBlank String username,
        @NotBlank String password
){}
