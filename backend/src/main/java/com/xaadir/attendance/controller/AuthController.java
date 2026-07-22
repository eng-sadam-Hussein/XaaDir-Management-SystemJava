package com.xaadir.attendance.controller;

import com.xaadir.attendance.dto.AuthDtos;
import com.xaadir.attendance.dto.UserDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.AuthService;
import com.xaadir.attendance.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final CurrentUserService currentUser;

    @PostMapping("/bootstrap-admin")
    public ResponseEntity<ApiResponse<UserDtos.UserResponse>> bootstrap(@Valid @RequestBody AuthDtos.BootstrapAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Initial administrator created", authService.bootstrapAdmin(request)));
    }

    @PostMapping("/login")
    public ApiResponse<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        return ApiResponse.ok("Login successful", authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserDtos.UserResponse> me() {
        return ApiResponse.ok("Authenticated user", authService.me(currentUser.id()));
    }

    @PutMapping("/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody AuthDtos.ChangePasswordRequest request) {
        authService.changePassword(currentUser.id(), request);
        return ApiResponse.ok("Password changed successfully");
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok("Logout acknowledged; remove the JWT token from the client");
    }
}
