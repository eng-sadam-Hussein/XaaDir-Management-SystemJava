package com.xaadir.attendance.security;

import com.xaadir.attendance.exception.BadRequestException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    public Long id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new BadRequestException("No authenticated user is available");
        }
        return principal.id();
    }

    public UserPrincipal principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new BadRequestException("No authenticated user is available");
        }
        return principal;
    }

    public boolean hasAnyRole(String... roles) {
        var authorities = principal().authorities().stream().map(Object::toString).collect(java.util.stream.Collectors.toSet());
        for (String role : roles) if (authorities.contains("ROLE_" + role)) return true;
        return false;
    }
}
