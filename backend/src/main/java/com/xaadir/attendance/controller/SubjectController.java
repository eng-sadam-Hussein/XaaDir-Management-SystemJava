package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.SubjectStatus;
import com.xaadir.attendance.dto.AcademicDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.SubjectService;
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
@RequestMapping("/api/v1/subjects")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
public class SubjectController {
    private final SubjectService service; private final CurrentUserService currentUser;
    @GetMapping public ApiResponse<PageResponse<AcademicDtos.SubjectResponse>> list(@RequestParam(required = false) String search,
        @RequestParam(required = false) SubjectStatus status, @PageableDefault(size = 20, sort = "subjectName") Pageable pageable) {
        return ApiResponse.ok("Subjects retrieved", service.list(search, status, pageable));
    }
    @GetMapping("/{id}") public ApiResponse<AcademicDtos.SubjectResponse> get(@PathVariable Long id) { return ApiResponse.ok("Subject retrieved", service.get(id)); }
    @PostMapping public ResponseEntity<ApiResponse<AcademicDtos.SubjectResponse>> create(@Valid @RequestBody AcademicDtos.SubjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Subject created", service.create(request, currentUser.id())));
    }
    @PutMapping("/{id}") public ApiResponse<AcademicDtos.SubjectResponse> update(@PathVariable Long id, @Valid @RequestBody AcademicDtos.SubjectRequest request) {
        return ApiResponse.ok("Subject updated", service.update(id, request, currentUser.id()));
    }
    @DeleteMapping("/{id}") public ApiResponse<Void> deactivate(@PathVariable Long id) {
        service.deactivate(id, currentUser.id()); return ApiResponse.ok("Subject deactivated");
    }
}
