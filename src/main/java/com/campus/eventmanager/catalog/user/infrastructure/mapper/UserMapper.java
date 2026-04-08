package com.campus.eventmanager.catalog.user.infrastructure.mapper;

import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.catalog.user.infrastructure.entity.UserEntity;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toDomain(UserEntity entity);

    UserEntity toEntity(User domain);

    default String map(Email email) {
        return email != null ? email.value() : null;
    }

    default Email map(String email) {
        return email != null ? new Email(email) : null;
    }

    default UUID map(UserId userId) {
        return userId != null ? userId.value() : null;
    }

    default UserId map(UUID userId) {
        return userId != null ? new UserId(userId) : null;
    }

}