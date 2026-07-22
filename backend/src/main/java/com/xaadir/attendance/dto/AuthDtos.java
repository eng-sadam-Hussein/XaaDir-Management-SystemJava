package com.xaadir.attendance.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record BootstrapAdminRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Size(max = 80) String username,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @Size(max = 30) String phone
    ) {}

    public record LoginRequest(@NotBlank String login, @NotBlank String password) {}

    public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, max = 72) String newPassword
    ) {}

    public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds, UserDtos.UserResponse user) {}
}
