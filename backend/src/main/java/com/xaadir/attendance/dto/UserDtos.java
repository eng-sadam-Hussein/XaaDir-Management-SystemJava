package com.xaadir.attendance.dto;

import com.xaadir.attendance.domain.enums.RoleName;
import com.xaadir.attendance.domain.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.Set;

public final class UserDtos {
    private UserDtos() {}

    public record UserCreateRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Size(max = 80) String username,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @Size(max = 30) String phone,
        @NotEmpty Set<RoleName> roles
    ) {}

    public record UserUpdateRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 30) String phone,
        UserStatus status,
        @NotEmpty Set<RoleName> roles
    ) {}

    public record AdminResetPasswordRequest(
        @NotBlank @Size(min = 8, max = 72) String newPassword
    ) {}

    public record UserResponse(
        Long id, String fullName, String username, String email, String phone, UserStatus status,
        Set<RoleName> roles, OffsetDateTime lastLoginAt, OffsetDateTime createdAt, OffsetDateTime updatedAt
    ) {}
}
