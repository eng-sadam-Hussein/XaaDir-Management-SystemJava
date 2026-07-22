package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.EnrollmentStatus;
import com.xaadir.attendance.dto.EnrollmentDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.EnrollmentService;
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

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
public class EnrollmentController {
    private final EnrollmentService service; private final CurrentUserService currentUser;
    @GetMapping public ApiResponse<PageResponse<EnrollmentDtos.EnrollmentResponse>> list(
        @RequestParam(required = false) Long studentId, @RequestParam(required = false) Long classId,
        @RequestParam(required = false) Long termId, @RequestParam(required = false) EnrollmentStatus status,
        @PageableDefault(size = 20, sort = "enrollmentDate") Pageable pageable) {
        return ApiResponse.ok("Enrollments retrieved", service.list(studentId, classId, termId, status, pageable));
    }
    @GetMapping("/{id}") public ApiResponse<EnrollmentDtos.EnrollmentResponse> get(@PathVariable Long id) { return ApiResponse.ok("Enrollment retrieved", service.get(id)); }
    @PostMapping public ResponseEntity<ApiResponse<EnrollmentDtos.EnrollmentResponse>> create(@Valid @RequestBody EnrollmentDtos.EnrollmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Enrollment created", service.create(request, currentUser.id())));
    }
    @PutMapping("/{id}") public ApiResponse<EnrollmentDtos.EnrollmentResponse> update(@PathVariable Long id, @Valid @RequestBody EnrollmentDtos.EnrollmentRequest request) {
        return ApiResponse.ok("Enrollment updated", service.update(id, request, currentUser.id()));
    }
    @PatchMapping("/{id}/status") public ApiResponse<EnrollmentDtos.EnrollmentResponse> status(@PathVariable Long id,
        @RequestParam EnrollmentStatus status, @RequestParam(required = false) LocalDate endDate) {
        return ApiResponse.ok("Enrollment status updated", service.transferOrClose(id, status, endDate, currentUser.id()));
    }
}
