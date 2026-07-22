package com.xaadir.attendance.security;

import com.xaadir.attendance.domain.entity.User;
import com.xaadir.attendance.domain.enums.UserStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record UserPrincipal(
    Long id,
    String username,
    String password,
    UserStatus status,
    Collection<? extends GrantedAuthority> authorities
) implements UserDetails {
    public static UserPrincipal from(User user) {
        List<SimpleGrantedAuthority> authorities = user.getUserRoles().stream()
            .map(ur -> new SimpleGrantedAuthority("ROLE_" + ur.getRole().getName().toUpperCase()))
            .distinct()
            .toList();
        return new UserPrincipal(user.getId(), user.getUsername(), user.getPasswordHash(), user.getStatus(), authorities);
    }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return username; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return status != UserStatus.SUSPENDED; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return status == UserStatus.ACTIVE; }
}
