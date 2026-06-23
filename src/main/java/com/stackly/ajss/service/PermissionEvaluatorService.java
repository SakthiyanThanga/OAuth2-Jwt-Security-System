package com.stackly.ajss.service;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class PermissionEvaluatorService {

    public boolean hasPermission(
            Authentication auth,
            String permission
    ) {

        return auth.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority()
                                .equals(permission));
    }
}
