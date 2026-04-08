package com.campus.eventmanager.iam.application.service.impl;

import com.campus.eventmanager.catalog.user.application.dto.UserAuthDTO;
import com.campus.eventmanager.catalog.user.application.service.contract.UserCommandService;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.iam.application.commands.LoginUserCommand;
import com.campus.eventmanager.iam.application.commands.RegisterStudentCommand;
import com.campus.eventmanager.iam.application.commands.RegisterTeacherCommand;
import com.campus.eventmanager.iam.application.dto.LoginResponse;
import com.campus.eventmanager.iam.application.service.contract.AuthService;
import com.campus.eventmanager.iam.application.service.contract.TokenProviderService;
import com.campus.eventmanager.iam.domain.model.TokenPayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Transactional
@Service
public class AuthServiceImpl implements AuthService {

    private final UserCommandService userCommandService;

    private final TokenProviderService tokenProviderService;

    private final AuthenticationManager authenticationManager;
    private final UserQueriesService userQueriesService;

    public AuthServiceImpl(
            UserCommandService userCommandService,
            TokenProviderService tokenProviderService,
            AuthenticationManager authenticationManager,
            UserQueriesService userQueriesService) {
        this.userCommandService = userCommandService;
        this.tokenProviderService = tokenProviderService;
        this.authenticationManager = authenticationManager;
        this.userQueriesService = userQueriesService;
    }

    private String generateAccessToken (UserAuthDTO user) {
        // Set the token payload
        var payload = new TokenPayload(
                user.userId().value(),
                user.name(),
                user.role(),
                user.status()
        );

        return tokenProviderService
                .generateToken(payload);
    }

    @Override
    public void registerTeacher(RegisterTeacherCommand command) {
        log.info("Processing request for register teacher");

        // Delegate the command to user command service
        userCommandService.registerTeacher(command);
    }

    @Override
    public void registerStudent(RegisterStudentCommand command) {
        log.info("Processing request for register student");

        userCommandService.registerStudent(command);
    }

    @Override
    public LoginResponse login(LoginUserCommand command) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        command.username(),
                        command.password()
                )
        );


        // Fetch user details
        UserAuthDTO user = userQueriesService
                .getUserByUsername(command.username());

        log.info("User authenticated, generating access response");

        return new LoginResponse(
                user.name(),
                user.email().value(),
                generateAccessToken(user)
        );
    }
}
