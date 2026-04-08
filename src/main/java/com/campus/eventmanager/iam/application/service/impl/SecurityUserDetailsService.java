package com.campus.eventmanager.iam.application.service.impl;

import com.campus.eventmanager.catalog.user.application.dto.UserAuthDTO;
import com.campus.eventmanager.catalog.user.application.service.contract.UserQueriesService;
import com.campus.eventmanager.iam.infrastructure.security.SecurityUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class SecurityUserDetailsService implements UserDetailsService {

    final private UserQueriesService userQueriesService;

    public SecurityUserDetailsService(UserQueriesService userQueriesService) {
        this.userQueriesService = userQueriesService;
    }

    // Service which fetch user credentials from db when validating the jwt
    @Transactional(readOnly = true)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAuthDTO domainUser = userQueriesService
                .getUserByUsername(username);

        return new SecurityUser(domainUser);
    }
}
