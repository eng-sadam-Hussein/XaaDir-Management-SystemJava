package com.xaadir.attendance.security;

import com.xaadir.attendance.domain.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {
    @Test
    void generatesAndValidatesToken() {
        String secret = Base64.getEncoder().encodeToString(
            "a-very-long-local-test-secret-for-xaadir-attendance-2026".getBytes(StandardCharsets.UTF_8));
        JwtService service = new JwtService(secret, 15);
        UserPrincipal principal = new UserPrincipal(1L, "admin", "hash", UserStatus.ACTIVE,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        String token = service.generateToken(principal);
        assertEquals("admin", service.extractUsername(token));
        assertTrue(service.isValid(token, principal));
    }
}
