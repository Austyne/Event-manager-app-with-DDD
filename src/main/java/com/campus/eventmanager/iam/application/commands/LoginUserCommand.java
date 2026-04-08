package com.campus.eventmanager.iam.application.commands;

public record LoginUserCommand (
        String username,
        String password
){}
