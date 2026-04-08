package com.campus.eventmanager.catalog.event.presentation.dto;


import jakarta.validation.constraints.NotNull;


import org.springframework.validation.annotation.Validated;

import com.campus.eventmanager.catalog.event.domain.model.valueobj.EventId;


@Validated
public record DeletEventRequest(
        @NotNull EventId eventId) {
}
