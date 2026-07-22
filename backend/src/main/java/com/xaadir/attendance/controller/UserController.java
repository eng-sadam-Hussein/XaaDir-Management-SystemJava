package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.UserStatus;
import com.xaadir.attendance.dto.UserDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.UserService;
import com.xaadir.attendance.web.ApiResponse;
import com.xaadir.attendance.web.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService service;
    private final CurrentUserService currentUser;

    @GetMapping
    public ApiResponse<PageResponse<UserDtos.UserResponse>> list(@RequestParam(required = false) String search,
        @RequestParam(required = false) UserStatus status, @PageableDefault(size = 20, sort = "fullName") Pageable pageable) {
        return ApiResponse.ok("Users retrieved", service.list(search, status, pageable));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDtos.UserResponse> get(@PathVariable Long id) { return ApiResponse.ok("User retrieved", service.get(id)); }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDtos.UserResponse>> create(@Valid @RequestBody UserDtos.UserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("User created", service.create(request, currentUser.id())));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserDtos.UserResponse> update(@PathVariable Long id, @Valid @RequestBody UserDtos.UserUpdateRequest request) {
        return ApiResponse.ok("User updated", service.update(id, request, currentUser.id()));
    }

    @PatchMapping("/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id,
        @Valid @RequestBody UserDtos.AdminResetPasswordRequest request) {
        service.resetPassword(id, request.newPassword(), currentUser.id());
        return ApiResponse.ok("User password reset successfully");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id, currentUser.id()); return ApiResponse.ok("User deactivated");
    }
}
