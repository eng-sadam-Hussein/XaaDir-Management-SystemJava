package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.ClassroomStatus;
import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.ClassroomService;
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
@RequestMapping("/api/v1/classes")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
public class ClassroomController {
    private final ClassroomService service; private final CurrentUserService currentUser;
    @GetMapping public ApiResponse<PageResponse<AcademicDtos.ClassroomResponse>> list(@RequestParam(required = false) String search,
        @RequestParam(required = false) ClassroomStatus status, @PageableDefault(size = 20, sort = "className") Pageable pageable) {
        return ApiResponse.ok("Classes retrieved", service.list(search, status, pageable));
    }
    @GetMapping("/{id}") public ApiResponse<AcademicDtos.ClassroomResponse> get(@PathVariable Long id) { return ApiResponse.ok("Class retrieved", service.get(id)); }
    @PostMapping public ResponseEntity<ApiResponse<AcademicDtos.ClassroomResponse>> create(@Valid @RequestBody AcademicDtos.ClassroomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Class created", service.create(request, currentUser.id())));
    }
    @PutMapping("/{id}") public ApiResponse<AcademicDtos.ClassroomResponse> update(@PathVariable Long id, @Valid @RequestBody AcademicDtos.ClassroomRequest request) {
        return ApiResponse.ok("Class updated", service.update(id, request, currentUser.id()));
    }
    @DeleteMapping("/{id}") public ApiResponse<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id, currentUser.id()); return ApiResponse.ok("Class deactivated");
    }
}
