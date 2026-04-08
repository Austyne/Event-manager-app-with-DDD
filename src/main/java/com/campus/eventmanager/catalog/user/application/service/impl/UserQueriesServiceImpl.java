package com.campus.eventmanager.catalog.user.application.service.impl;

import com.campus.eventmanager.catalog.user.application.dto.UserAuthDTO;
import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.catalog.user.application.mapper.UserDTOMapper;
import com.campus.eventmanager.catalog.user.application.repository.UserRepository;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.catalog.user.application.mapper.UserAuthMapper;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.shared.application.adapters.CurrentUserProvider;
import com.campus.eventmanager.shared.domain.exceptions.UnauthorizedActionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;


// Service for read only
@Slf4j
@Transactional(readOnly = true)
@Service
public class UserQueriesServiceImpl implements UserQueriesService {

    private final UserAuthMapper userAuthMapper;
    private final UserDTOMapper userResponseMapper;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public UserQueriesServiceImpl(
            UserAuthMapper userAuthMapper,
            UserDTOMapper userResponseMapper,
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider) {
        this.userAuthMapper = userAuthMapper;
        this.userResponseMapper = userResponseMapper;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public UserAuthDTO getUserByUsername(String username) {
        return userRepository
                .getUserByUsername(username)
                .map(userAuthMapper::toDTO)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Override
    public UserResponse getUserById(UserId id) {
        // Check the role is ADMIN
        if (!currentUserProvider.hasRole(Role.ADMIN)) {
            throw new UnauthorizedActionException("Access denied");
        }

        User user = userRepository.getUserById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return userResponseMapper
                .toResponse(user);
    }

    @Override
    public boolean existsUserByUsername(String username) {
        return userRepository
                .getUserByUsername(username)
                .isPresent();
    }

    @Override
    public boolean existsUserByEmail(String email) {
        return userRepository
                .getUserByEmail(new Email(email))
                .isPresent();
    }

    @Override
    public Set<UserResponse> getPendingUsers() {
        Set<User> users = userRepository
                .getPendingUsers();

        if (users.isEmpty()) return Set.of();

        return users.stream()
                .map(userResponseMapper::toResponse)
                .collect(Collectors.toSet());
    }
}
