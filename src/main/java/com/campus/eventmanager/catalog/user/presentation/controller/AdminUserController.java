package com.campus.eventmanager.catalog.user.presentation.controller;

import com.campus.eventmanager.catalog.user.application.commands.ActivateUserAccountCommand;
import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.catalog.user.application.service.contract.UserCommandService;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.catalog.user.presentation.dto.ActivateUserAccountRequest;
import com.campus.eventmanager.catalog.user.presentation.mapper.UserRestMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.UUID;

@RequestMapping("/api/admin/user")
@RestController
public class AdminUserController {

    private final UserQueriesService userQueriesService;
    private final UserCommandService userCommandService;
    private final UserRestMapper userRestMapper;

    public AdminUserController(
            UserQueriesService userQueriesService,
            UserCommandService userCommandService,
            UserRestMapper userRestMapper) {
        this.userQueriesService = userQueriesService;
        this.userCommandService = userCommandService;
        this.userRestMapper = userRestMapper;
    }

    @GetMapping("{id}")
    ResponseEntity<UserResponse> getUserById (
            @NotNull @PathVariable UUID id
    ) {
        UserResponse response = userQueriesService
                .getUserById(
                        new UserId(id)
                );

        return ResponseEntity.ok(response);
    }

    // Get pending accounts
    @GetMapping("/account/pending")
    public ResponseEntity<Set<UserResponse>> getPendingUsers () {
        return ResponseEntity.ok(
            userQueriesService.getPendingUsers()
        );
    }

    // Activate pending account
    @PostMapping("/account/activate")
    public ResponseEntity<UserResponse> activateAccount (
            @RequestBody @Valid ActivateUserAccountRequest request
    ) {

        // Map to command
        ActivateUserAccountCommand command = userRestMapper
                .toCommand(request);

        // Call the service
        return ResponseEntity.ok(
                userCommandService.activateUserAccount(command)
        );
    }

}
