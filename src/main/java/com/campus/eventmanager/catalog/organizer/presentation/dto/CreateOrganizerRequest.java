package com.campus.eventmanager.catalog.organizer.presentation.dto;

import java.util.UUID;

import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;

@Validated
public record CreateOrganizerRequest(
        @NotNull UUID userId) {

}
