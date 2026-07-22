package com.xaadir.attendance.util;

import com.xaadir.attendance.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordPolicyTest {
    @Test
    void acceptsStrongPassword() {
        assertDoesNotThrow(() -> PasswordPolicy.validate("Strong@2026"));
    }

    @Test
    void rejectsWeakPassword() {
        assertThrows(BadRequestException.class, () -> PasswordPolicy.validate("password"));
    }
}
