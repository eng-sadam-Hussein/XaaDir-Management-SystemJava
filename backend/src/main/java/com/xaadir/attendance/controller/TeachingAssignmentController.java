package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.AssignmentStatus;
import com.xaadir.attendance.dto.AssignmentDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.TeachingAssignmentService;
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

import java.util.List;

@RestController
@RequestMapping("/api/v1/teaching-assignments")
@RequiredArgsConstructor
public class TeachingAssignmentController {
    private final TeachingAssignmentService service; private final CurrentUserService currentUser;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<PageResponse<AssignmentDtos.AssignmentResponse>> list(@RequestParam(required = false) Long teacherId,
        @RequestParam(required = false) Long classId, @RequestParam(required = false) Long subjectId,
        @RequestParam(required = false) Long termId, @RequestParam(required = false) AssignmentStatus status,
        @PageableDefault(size = 20, sort = "effectiveFrom") Pageable pageable) {
        return ApiResponse.ok("Teaching assignments retrieved", service.list(teacherId, classId, subjectId, termId, status, pageable));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<List<AssignmentDtos.AssignmentResponse>> mine() { return ApiResponse.ok("My assignments retrieved", service.mine(currentUser.id())); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<AssignmentDtos.AssignmentResponse> get(@PathVariable Long id) { return ApiResponse.ok("Assignment retrieved", service.get(id)); }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ResponseEntity<ApiResponse<AssignmentDtos.AssignmentResponse>> create(@Valid @RequestBody AssignmentDtos.AssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Teaching assignment created", service.create(request, currentUser.id())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<AssignmentDtos.AssignmentResponse> update(@PathVariable Long id, @Valid @RequestBody AssignmentDtos.AssignmentRequest request) {
        return ApiResponse.ok("Teaching assignment updated", service.update(id, request, currentUser.id()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<Void> deactivate(@PathVariable Long id) { service.deactivate(id, currentUser.id()); return ApiResponse.ok("Teaching assignment deactivated"); }
}
