package com.campus.eventmanager.catalog.user.presentation.dto;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public record ActivateUserAccountRequest(
       @NotNull UUID userId
){
}
