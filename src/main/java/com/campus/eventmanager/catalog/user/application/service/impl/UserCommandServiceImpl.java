package com.campus.eventmanager.catalog.user.application.service.impl;

import com.campus.eventmanager.catalog.user.application.commands.ActivateUserAccountCommand;
import com.campus.eventmanager.catalog.user.application.commands.PromoteStudentCommand;
import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.catalog.user.application.mapper.UserDTOMapper;
import com.campus.eventmanager.catalog.user.application.repository.UserRepository;
import com.campus.eventmanager.catalog.user.application.service.contract.UserCommandService;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.catalog.user.domain.exceptions.InvalidUsernameException;
import com.campus.eventmanager.catalog.user.domain.exceptions.UserNotFoundException;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.iam.application.commands.RegisterStudentCommand;
import com.campus.eventmanager.iam.application.commands.RegisterTeacherCommand;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.application.adapters.PasswordHasher;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Transactional
@Service
public class UserCommandServiceImpl implements UserCommandService {

    final private PasswordHasher passwordHasher;
    private final UserRepository userRepository;
    private final UserDTOMapper userResponseMapper;
    private final CurrentUserProvider currentUserProvider;
    private final UserQueriesService userQueriesService;

    public UserCommandServiceImpl(
            PasswordHasher passwordHasher,
            UserRepository userRepository, UserDTOMapper userResponseMapper, CurrentUserProvider currentUserProvider, UserQueriesService userQueriesService)
    {
        this.passwordHasher = passwordHasher;
        this.userRepository = userRepository;
        this.userResponseMapper = userResponseMapper;
        this.currentUserProvider = currentUserProvider;
        this.userQueriesService = userQueriesService;
    }

    // Aux method for managing general registration
    private void handleSaveUser (
            String username,
            String password,
            String email,
            Role role
    ) {
        // Check if credentials are valid
        if (userQueriesService.existsUserByUsername(username)) {
            throw new InvalidUsernameException("Username already exists");
        }

        if (userQueriesService.existsUserByEmail(email)) {
            throw new InvalidUsernameException("Email already in use");
        }

        // Hash the password
        String hashedPassword = passwordHasher
                .encode(password);

        // Create the new user
        var user = new User(
                username,
                email,
                hashedPassword,
                role
        );

        // Save user into db
        userRepository.save(user);

        log.info("Saving the account with status: {}", user.getStatus());
    }

    @Override
    public void registerStudent(RegisterStudentCommand command) {
        handleSaveUser(
                command.username(),
                command.password(),
                command.email(),
                Role.STUDENT
        );
    }

    @Override
    public void registerTeacher(RegisterTeacherCommand command) {
        handleSaveUser(
                command.username(),
                command.password(),
                command.email(),
                Role.TEACHER
        );
    }

    @Override
    public UserResponse activateUserAccount(ActivateUserAccountCommand command) {
        // Check the user exists
        User user = userRepository
                .getUserById(
                        new UserId(command.userId())
                )
                .orElseThrow(
                        () -> new UserNotFoundException("User not found")
                );

        // Update the status to active
        user.activate();

        // Save changes
        return userResponseMapper
                .toResponse(
                        userRepository.save(user)
                );
    }

    @Override
    public void promoteStudent(PromoteStudentCommand command) {
        log.info("Validating permissions");

        // If the request was made by a student is not valid
        if (currentUserProvider.hasRole(Role.STUDENT) ||
                currentUserProvider.hasRole(Role.STUDENT_ORGANIZER)
        ) {
            throw new UnauthorizedActionException("Access denied, students cannot promote other students");
        }

        // If it's a teacher with account pending o inactive
        if (currentUserProvider.hasRole(Role.TEACHER) &&
                !currentUserProvider.hasAccountStatus(UserAccountStatus.ACTIVE)) {
            throw new UnauthorizedActionException("Access denied, account waiting for validation");
        }

        // Fetch the user
        User user = userRepository
                .getUserByEmail(
                        new Email(command.email())
                )
                .orElseThrow(
                        () -> new UsernameNotFoundException("User not found")
                );

        // The entity manages the logic
        user.promoteStudent();

        log.info("Updating user");
        userRepository.save(user);

    }
}
