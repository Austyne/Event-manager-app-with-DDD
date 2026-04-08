package com.campus.eventmanager.catalog.user.application.service.contract;

import com.campus.eventmanager.catalog.user.application.dto.UserAuthDTO;
import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.catalog.user.domain.model.valueobj.UserId;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public interface UserQueriesService {

    UserAuthDTO getUserByUsername(
            String username
    );

    UserResponse getUserById (UserId id);

    boolean existsUserByUsername (String username);

    boolean existsUserByEmail (String email);

    Set<UserResponse> getPendingUsers ();
}
