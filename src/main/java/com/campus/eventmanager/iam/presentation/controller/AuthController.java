package com.campus.eventmanager.iam.presentation.controller;

import com.campus.eventmanager.iam.application.commands.LoginUserCommand;
import com.campus.eventmanager.iam.application.commands.RegisterStudentCommand;
import com.campus.eventmanager.iam.application.commands.RegisterTeacherCommand;
import com.campus.eventmanager.iam.application.dto.LoginResponse;
import com.campus.eventmanager.iam.application.service.contract.AuthService;
import com.campus.eventmanager.iam.presentation.dto.LoginUserRequest;
import com.campus.eventmanager.iam.presentation.dto.RegisterStudentRequest;
import com.campus.eventmanager.iam.presentation.dto.RegisterTeacherRequest;
import com.campus.eventmanager.iam.presentation.mapper.AuthRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/auth")
@RestController
public class AuthController {

    private final AuthRestMapper authRestMapper;
    private final AuthService authService;

    public AuthController(
            AuthRestMapper registerTeacherMapper,
            AuthService authService) {
        this.authRestMapper = registerTeacherMapper;
        this.authService = authService;
    }

    @PostMapping("/register/teacher")
    public ResponseEntity<Void> registerTeacher (
            @Valid @RequestBody RegisterTeacherRequest request
    ) {
        RegisterTeacherCommand command = authRestMapper
                .toCommand(request);

        // Call the service for managing the command
        authService.registerTeacher(command);

        return ResponseEntity
                .status(HttpStatus.CREATED).build();
    }

    @PostMapping("/register/student")
    public ResponseEntity<Void> registerStudent (
            @Valid @RequestBody RegisterStudentRequest request
    ) {
        RegisterStudentCommand command = authRestMapper
                .toCommand(request);

        authService.registerStudent(command);

        return ResponseEntity
                .status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login (
            @Valid @RequestBody LoginUserRequest request
    ) {
        LoginUserCommand command = authRestMapper
                .toCommand(request);

        LoginResponse response = authService
                .login(command);

        return ResponseEntity.ok(response);
    }

}
