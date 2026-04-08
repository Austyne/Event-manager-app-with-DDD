package com.campus.eventmanager.catalog.user.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public record PromoteStudentRequest (
        @NotBlank @Email String email
) {
}
