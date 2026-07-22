package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.TeacherStatus;
import com.xaadir.attendance.dto.TeacherDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.TeacherService;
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
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
public class TeacherController {
    private final TeacherService service;
    private final CurrentUserService currentUser;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<PageResponse<TeacherDtos.TeacherResponse>> list(@RequestParam(required = false) String search,
        @RequestParam(required = false) TeacherStatus status, @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ApiResponse.ok("Teachers retrieved", service.list(search, status, pageable));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<TeacherDtos.TeacherResponse> me() { return ApiResponse.ok("Teacher profile retrieved", service.me(currentUser.id())); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<TeacherDtos.TeacherResponse> get(@PathVariable Long id) { return ApiResponse.ok("Teacher retrieved", service.get(id)); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TeacherDtos.TeacherResponse>> create(@Valid @RequestBody TeacherDtos.TeacherCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Teacher created", service.create(request, currentUser.id())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<TeacherDtos.TeacherResponse> update(@PathVariable Long id, @Valid @RequestBody TeacherDtos.TeacherUpdateRequest request) {
        return ApiResponse.ok("Teacher updated", service.update(id, request, currentUser.id()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id, currentUser.id()); return ApiResponse.ok("Teacher deactivated");
    }
}
