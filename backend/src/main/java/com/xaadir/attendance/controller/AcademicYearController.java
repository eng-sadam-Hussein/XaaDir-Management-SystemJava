package com.xaadir.attendance.controller;

import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.AcademicYearService;
import com.xaadir.attendance.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/academic-years")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
public class AcademicYearController {
    private final AcademicYearService service; private final CurrentUserService currentUser;
    @GetMapping public ApiResponse<List<AcademicDtos.AcademicYearResponse>> list() { return ApiResponse.ok("Academic years retrieved", service.list()); }
    @GetMapping("/{id}") public ApiResponse<AcademicDtos.AcademicYearResponse> get(@PathVariable Long id) { return ApiResponse.ok("Academic year retrieved", service.get(id)); }
    @PostMapping public ResponseEntity<ApiResponse<AcademicDtos.AcademicYearResponse>> create(@Valid @RequestBody AcademicDtos.AcademicYearRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Academic year created", service.create(request, currentUser.id())));
    }
    @PutMapping("/{id}") public ApiResponse<AcademicDtos.AcademicYearResponse> update(@PathVariable Long id, @Valid @RequestBody AcademicDtos.AcademicYearRequest request) {
        return ApiResponse.ok("Academic year updated", service.update(id, request, currentUser.id()));
    }
    @PatchMapping("/{id}/current") public ApiResponse<AcademicDtos.AcademicYearResponse> current(@PathVariable Long id) {
        return ApiResponse.ok("Current academic year updated", service.setCurrent(id, currentUser.id()));
    }
}
