package com.campus.eventmanager.catalog.user.infrastructure.persistance;

import com.campus.eventmanager.catalog.user.application.repository.UserRepository;
import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.enums.UserAccountStatus;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import com.campus.eventmanager.catalog.user.infrastructure.entity.UserEntity;
import com.campus.eventmanager.catalog.user.infrastructure.mapper.UserMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final JpaUserRepository jpaUserRepository;
    private final UserMapper userMapper;

    public UserRepositoryImpl(
            JpaUserRepository jpaUserRepository,
            UserMapper userMapper
    ) {
        this.jpaUserRepository = jpaUserRepository;
        this.userMapper = userMapper;
    }

    @Override
    public Optional<User> getUserByUsername(String username) {
        Optional<UserEntity> entity = jpaUserRepository
                .findByName(username);

        return entity.map(userMapper::toDomain);
    }

    @Override
    public Optional<User> getUserById(UserId userId) {
        Optional<UserEntity> entity = jpaUserRepository
                .findById(userId.value());

        return entity.map(userMapper::toDomain);
    }

    @Override
    public Optional<User> getUserByEmail(Email email) {
        Optional<UserEntity> entity = jpaUserRepository
                .findByEmail(email.value());

        return entity.map(userMapper::toDomain);
    }

    @Override
    public User save(User user) {
        var entity = userMapper.toEntity(user);
        // Return the saved user
        return userMapper
                .toDomain(
                        jpaUserRepository.save(entity)
                );
    }

    @Override
    public Set<User> getPendingUsers() {
        return jpaUserRepository
                .getUserEntitiesByStatus(
                        UserAccountStatus.PENDING
                )
                .stream()
                .map(userMapper::toDomain)
                .collect(Collectors.toSet());
    }

}
