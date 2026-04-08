package com.campus.eventmanager.iam.service;

import com.campus.eventmanager.catalog.user.application.dto.UserAuthDTO;
import com.campus.eventmanager.catalog.user.application.service.contract.UserCommandService;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.iam.application.commands.LoginUserCommand;
import com.campus.eventmanager.iam.application.commands.RegisterStudentCommand;
import com.campus.eventmanager.iam.application.commands.RegisterTeacherCommand;
import com.campus.eventmanager.iam.application.dto.LoginResponse;
import com.campus.eventmanager.iam.application.service.contract.TokenProviderService;
import com.campus.eventmanager.iam.application.service.impl.AuthServiceImpl;
import com.campus.eventmanager.iam.domain.model.TokenPayload;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserCommandService userCommandService;
    @Mock
    private TokenProviderService tokenProviderService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserQueriesService userQueriesService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Nested
    @DisplayName("Registration Tests")
    class RegistrationTests {

        @Test
        @DisplayName("Should delegate teacher registration to UserCommandService")
        void shouldRegisterTeacher() {
            // Arrange
            RegisterTeacherCommand command = new RegisterTeacherCommand(
                    "John Doe",
                    "pass123",
                    "john@test.com",
                    Role.TEACHER
            );

            // Act
            authService.registerTeacher(command);

            // Assert
            verify(userCommandService).registerTeacher(command);
        }

        @Test
        @DisplayName("Should delegate student registration to UserCommandService")
        void shouldRegisterStudent() {
            // Arrange
            RegisterStudentCommand command = new RegisterStudentCommand(
                    "Jane Doe",
                    "pass123",
                    "jane@test.com",
                    Role.STUDENT
            );

            // Act
            authService.registerStudent(command);

            // Assert
            verify(userCommandService).registerStudent(command);
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should authenticate user and return token when credentials are valid")
        void shouldLoginSuccessfully() {
            // Arrange
            String username = "test@test.com";
            String password = "password";
            LoginUserCommand command = new LoginUserCommand(username, password);

            UserId userId = new UserId(UUID.randomUUID());
            UserAuthDTO userAuthDTO = new UserAuthDTO(
                    userId,
                    "Test User",
                    new Email(username),
                    password,
                    Role.TEACHER,
                    UserAccountStatus.ACTIVE
            );

            String generatedToken = "eyJhbGciOiJIUzI1NiJ9";

            // Mock successful authentication (returns null or Authentication object, logic ignores return)
            given(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .willReturn(null);

            // Mock user fetch
            given(userQueriesService.getUserByUsername(username)).willReturn(userAuthDTO);

            // Mock token generation
            given(tokenProviderService.generateToken(any(TokenPayload.class))).willReturn(generatedToken);

            // Act
            LoginResponse response = authService.login(command);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.accessToken()).isEqualTo(generatedToken);
            assertThat(response.email()).isEqualTo(username);
            assertThat(response.username()).isEqualTo("Test User");

            // Verify the payload passed to the token provider matches user data
            ArgumentCaptor<TokenPayload> payloadCaptor = ArgumentCaptor.forClass(TokenPayload.class);
            verify(tokenProviderService).generateToken(payloadCaptor.capture());

            TokenPayload capturedPayload = payloadCaptor.getValue();
            assertThat(capturedPayload.userId()).isEqualTo(userId.value());
            assertThat(capturedPayload.role()).isEqualTo(Role.TEACHER);
        }

        @Test
        @DisplayName("Should throw exception when authentication fails")
        void shouldThrowExceptionOnBadCredentials() {
            // Arrange
            LoginUserCommand command = new LoginUserCommand("wrong@user.com", "wrongPass");

            // Mock auth failure
            given(authenticationManager.authenticate(any()))
                    .willThrow(new BadCredentialsException("Bad credentials"));

            // Act & Assert
            assertThatThrownBy(() -> authService.login(command))
                    .isInstanceOf(BadCredentialsException.class);

            // Verify we never tried to fetch user details or generate token
            verify(userQueriesService, never()).getUserByUsername(any());
            verify(tokenProviderService, never()).generateToken(any());
        }
    }
}
