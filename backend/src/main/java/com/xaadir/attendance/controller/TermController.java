package com.xaadir.attendance.controller;

import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.TermService;
import com.xaadir.attendance.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/terms")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
public class TermController {
    private final TermService service; private final CurrentUserService currentUser;
    @GetMapping public ApiResponse<List<AcademicDtos.TermResponse>> list(@RequestParam(required = false) Long academicYearId) { return ApiResponse.ok("Terms retrieved", service.list(academicYearId)); }
    @GetMapping("/{id}") public ApiResponse<AcademicDtos.TermResponse> get(@PathVariable Long id) { return ApiResponse.ok("Term retrieved", service.get(id)); }
    @PostMapping public ResponseEntity<ApiResponse<AcademicDtos.TermResponse>> create(@Valid @RequestBody AcademicDtos.TermRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Term created", service.create(request, currentUser.id())));
    }
    @PutMapping("/{id}") public ApiResponse<AcademicDtos.TermResponse> update(@PathVariable Long id, @Valid @RequestBody AcademicDtos.TermRequest request) {
        return ApiResponse.ok("Term updated", service.update(id, request, currentUser.id()));
    }
    @PatchMapping("/{id}/activate") public ApiResponse<AcademicDtos.TermResponse> activate(@PathVariable Long id) {
        return ApiResponse.ok("Active term updated", service.activate(id, currentUser.id()));
    }
}
