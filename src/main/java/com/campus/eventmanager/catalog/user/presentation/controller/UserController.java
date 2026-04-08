package com.campus.eventmanager.catalog.user.presentation.controller;

import com.campus.eventmanager.catalog.user.application.commands.PromoteStudentCommand;
import com.campus.eventmanager.catalog.user.application.service.contract.UserCommandService;
import com.campus.eventmanager.catalog.user.presentation.dto.PromoteStudentRequest;
import com.campus.eventmanager.catalog.user.presentation.mapper.UserRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/user")
@RestController
public class UserController {

    private final UserRestMapper userRestMapper;
    private final UserCommandService userCommandService;

    public UserController(
            UserRestMapper promoteStudentMapper,
            UserCommandService userCommandService) {
        this.userRestMapper = promoteStudentMapper;
        this.userCommandService = userCommandService;
    }

    /**
     * Upgrade from student role to student organizer
     */
    @PostMapping("/student/promote")
    public ResponseEntity<Void> promoteStudent(
            @Valid @RequestBody PromoteStudentRequest request) {
        PromoteStudentCommand command = userRestMapper
                .toCommand(request);

        userCommandService.promoteStudent(command);

        return ResponseEntity.noContent().build();
    }

}
