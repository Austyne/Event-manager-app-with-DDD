package com.campus.eventmanager.catalog.user.application.mapper;

import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserDTOMapper {

    UserResponse toResponse (User user);

    default UserId map(UUID userId) {
        return userId != null ? new UserId(userId) : null;
    }

    default UUID map(UserId id) {
        return id != null ? id.value() : null;
    }

    default Email map(String email) {
        return email != null ? new Email(email) : null;
    }

    default String map(Email email) {
        return email != null ? email.value() : null;
    }

}
