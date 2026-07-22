package com.xaadir.attendance.util;

import com.xaadir.attendance.exception.BadRequestException;

public final class PasswordPolicy {
    private PasswordPolicy() {}

    public static void validate(String password) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new BadRequestException("Password must contain between 8 and 72 characters");
        }
        if (password.chars().noneMatch(Character::isUpperCase)
            || password.chars().noneMatch(Character::isLowerCase)
            || password.chars().noneMatch(Character::isDigit)
            || password.chars().allMatch(Character::isLetterOrDigit)) {
            throw new BadRequestException("Password must include uppercase, lowercase, number, and special character");
        }
    }
}
