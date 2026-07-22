package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.StudentStatus;
import com.xaadir.attendance.dto.StudentDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.StudentService;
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
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
public class StudentController {
    private final StudentService service;
    private final CurrentUserService currentUser;

    @GetMapping
    public ApiResponse<PageResponse<StudentDtos.StudentResponse>> list(@RequestParam(required = false) String search,
        @RequestParam(required = false) StudentStatus status, @PageableDefault(size = 20, sort = "fullName") Pageable pageable) {
        return ApiResponse.ok("Students retrieved", service.list(search, status, pageable));
    }
    @GetMapping("/{id}") public ApiResponse<StudentDtos.StudentResponse> get(@PathVariable Long id) { return ApiResponse.ok("Student retrieved", service.get(id)); }
    @PostMapping public ResponseEntity<ApiResponse<StudentDtos.StudentResponse>> create(@Valid @RequestBody StudentDtos.StudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Student created", service.create(request, currentUser.id())));
    }
    @PutMapping("/{id}") public ApiResponse<StudentDtos.StudentResponse> update(@PathVariable Long id, @Valid @RequestBody StudentDtos.StudentRequest request) {
        return ApiResponse.ok("Student updated", service.update(id, request, currentUser.id()));
    }
    @DeleteMapping("/{id}") public ApiResponse<Void> withdraw(@PathVariable Long id) {
        service.withdraw(id, currentUser.id()); return ApiResponse.ok("Student withdrawn");
    }
}
