package com.campus.eventmanager.catalog.user.domain.model;

import com.campus.eventmanager.catalog.user.domain.exceptions.InvalidAccountStatusException;
import com.campus.eventmanager.catalog.user.domain.exceptions.InvalidPasswordException;
import com.campus.eventmanager.catalog.user.domain.exceptions.InvalidRoleException;
import com.campus.eventmanager.catalog.user.domain.exceptions.InvalidUsernameException;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import lombok.*;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
public class User {

    @Setter
    @EqualsAndHashCode.Include
    private UserId userId;

    private String name;
    private Email email;
    private String password;
    private Role role;
    private UserAccountStatus status;

    public User(UserId userId, String name, Email email, String password, Role role, UserAccountStatus status) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.status = status;
    }

    // Business Logic Constructor (Used when registering a NEW user)
    public User(String name, String email, String password, Role role) {
        // Fields validations
        validateName(name);
        validatePassword(password);
        validateRole(role);

        this.name = name;
        this.email = new Email(email);
        this.password = password;
        this.role = role;
        this.status = determineInitialStatus(role);
    }

    // --- Public Setters (MapStruct needs these to write data) ---

    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    public void setEmail(String email) { // Changed input to String to match your logic, or keep as Email
        this.email = new Email(email);
    }

    // Overload for MapStruct if it passes an Email object directly
    public void setEmail(Email email) {
        this.email = email;
    }

    public void setPassword(String password) {
        validatePassword(password);
        this.password = password;
    }

    public void setRole(Role role) {
        validateRole(role);
        this.role = role;
    }

    public void setStatus(UserAccountStatus status) {
        if (status == null) {
            throw new InvalidAccountStatusException("Account Status cannot be null");
        }
        this.status = status;
    }

    public void promoteStudent () {
        // Check if is student
        if (!this.role.equals(Role.STUDENT)) {
            throw new IllegalArgumentException(
                    "Student not found"
            );
        }

        // Update the rol
        this.role = Role.STUDENT_ORGANIZER;
    }

    // For admin to accept teacher accounts
    public void activate() {
        if (this.status.equals(UserAccountStatus.ACTIVE)) {
            throw new IllegalArgumentException("Account already active");
        }
        this.status = UserAccountStatus.ACTIVE;
    }

    // --- Private Validation Methods ---

    private void validateName(String name) {
        if (name == null || name.trim().length() < 4) {
            throw new InvalidUsernameException("Username length must be greater than 3");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.trim().isBlank()) {
            throw new InvalidPasswordException("Password cannot be empty");
        }
    }

    private void validateRole(Role role) {
        if (role == null) {
            throw new InvalidRoleException("Role must be provided");
        }
    }

    // --- Private Logic Methods ---

    private UserAccountStatus determineInitialStatus(Role role) {
        if (Role.TEACHER.equals(role)) {
            return UserAccountStatus.PENDING;
        }
        return UserAccountStatus.ACTIVE;
    }
}