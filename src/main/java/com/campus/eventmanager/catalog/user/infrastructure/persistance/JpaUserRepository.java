package com.campus.eventmanager.catalog.user.infrastructure.persistance;

import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.infrastructure.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface JpaUserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByName(String name);

    Set<UserEntity> getUserEntitiesByStatus(UserAccountStatus status);

    Optional<UserEntity> findByEmail(String email);
}
