package com.campus.eventmanager.iam.application.commands;


import com.campus.eventmanager.catalog.user.domain.enums.Role;

public record RegisterStudentCommand(
         String username,
         String password,
         String email,
         Role role
) {}
