package com.campus.eventmanager.iam.service;


import com.campus.eventmanager.catalog.user.application.dto.UserAuthDTO;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.iam.application.service.impl.SecurityUserDetailsService;
import com.campus.eventmanager.iam.infrastructure.security.SecurityUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SecurityUserDetailsServiceTest {

    @Mock
    private UserQueriesService userQueriesService;

    @InjectMocks
    private SecurityUserDetailsService securityUserDetailsService;

    @Nested
    @DisplayName("loadUserByUsername")
    class LoadUserByUsernameTests {

        @Test
        @DisplayName("Should return UserDetails when user exists")
        void shouldReturnUserDetailsWhenUserExists() {
            // Arrange
            String username = "test@example.com";
            String password = "pass123";
            UserAuthDTO userAuthDTO = new UserAuthDTO(
                    new UserId(UUID.randomUUID()),
                    "Test User",
                    new Email(username),
                    password,
                    Role.STUDENT,
                    UserAccountStatus.ACTIVE
            );

            given(userQueriesService.getUserByUsername(username))
                    .willReturn(userAuthDTO);

            // Act
            UserDetails userDetails = securityUserDetailsService.loadUserByUsername(username);

            // Assert
            assertThat(userDetails).isNotNull();
            assertThat(userDetails).isInstanceOf(SecurityUser.class);

            verify(userQueriesService).getUserByUsername(username);
        }

        @Test
        @DisplayName("Should throw exception when UserQueriesService throws exception (e.g. user not found)")
        void shouldPropagateExceptionWhenUserNotFound() {
            // Arrange
            String username = "unknown@example.com";

            // Simulating the behavior where the domain service throws an exception if not found
            // Ideally, UserQueriesService throws a specific domain exception.
            // Since this class doesn't catch it, it should propagate.
            given(userQueriesService.getUserByUsername(username))
                    .willThrow(new UsernameNotFoundException("User not found"));

            // Act & Assert
            assertThatThrownBy(() -> securityUserDetailsService.loadUserByUsername(username))
                    .isInstanceOf(UsernameNotFoundException.class)
                    .hasMessage("User not found");
        }
    }
}