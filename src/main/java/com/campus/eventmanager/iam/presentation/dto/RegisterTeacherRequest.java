package com.campus.eventmanager.iam.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record RegisterTeacherRequest (
        @NotBlank String username,
        @NotBlank String password,
        @Email String email
){
}
