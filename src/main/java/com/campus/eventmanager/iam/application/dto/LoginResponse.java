package com.campus.eventmanager.iam.application.dto;

public record LoginResponse (
        String username,
        String email,
        String accessToken
) {}
