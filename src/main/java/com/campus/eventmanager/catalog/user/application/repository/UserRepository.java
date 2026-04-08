package com.campus.eventmanager.catalog.user.application.repository;

import com.campus.eventmanager.catalog.user.domain.model.User;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.Email;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

/**
 *  With this interface, whenever service call the user repo
 *  it won't depend on infrastructure layer
 */
@Repository
public interface UserRepository {

    Optional<User> getUserByUsername (String username);

    Optional<User> getUserById (UserId userId);

    Optional<User> getUserByEmail (Email email);

    User save (User user);

    Set<User> getPendingUsers ();
}
