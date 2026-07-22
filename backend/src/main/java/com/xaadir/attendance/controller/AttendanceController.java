package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.SessionStatus;
import com.xaadir.attendance.dto.AttendanceDtos;
import com.xaadir.attendance.security.CurrentUserService;
import com.xaadir.attendance.service.AttendanceService;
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
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER','TEACHER')")
public class AttendanceController {
    private final AttendanceService service; private final CurrentUserService currentUser;

    @GetMapping("/sessions")
    public ApiResponse<PageResponse<AttendanceDtos.SessionResponse>> list(@RequestParam(required = false) Long assignmentId,
        @RequestParam(required = false) LocalDate dateFrom, @RequestParam(required = false) LocalDate dateTo,
        @RequestParam(required = false) SessionStatus status, @PageableDefault(size = 20, sort = "sessionDate") Pageable pageable) {
        Long teacherUserId = currentUser.hasAnyRole("TEACHER") && !currentUser.hasAnyRole("ADMIN", "ACADEMIC_OFFICER") ? currentUser.id() : null;
        return ApiResponse.ok("Attendance sessions retrieved", service.list(assignmentId, teacherUserId, dateFrom, dateTo, status, pageable));
    }

    @GetMapping("/sessions/{id}")
    public ApiResponse<AttendanceDtos.SessionResponse> get(@PathVariable Long id) { return ApiResponse.ok("Attendance session retrieved", service.get(id)); }

    @PostMapping("/sessions")
    public ResponseEntity<ApiResponse<AttendanceDtos.SessionResponse>> create(@Valid @RequestBody AttendanceDtos.SessionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Attendance session created", service.create(request, currentUser.id())));
    }

    @PutMapping("/sessions/{id}")
    public ApiResponse<AttendanceDtos.SessionResponse> update(@PathVariable Long id, @Valid @RequestBody AttendanceDtos.SessionUpdateRequest request) {
        return ApiResponse.ok("Draft session updated", service.updateDraft(id, request, currentUser.id()));
    }

    @GetMapping("/sessions/{id}/eligible-students")
    public ApiResponse<List<AttendanceDtos.EligibleStudentResponse>> eligible(@PathVariable Long id) {
        return ApiResponse.ok("Eligible students retrieved", service.eligibleStudents(id));
    }

    @PutMapping("/sessions/{id}/records")
    public ApiResponse<AttendanceDtos.SessionResponse> saveRecords(@PathVariable Long id,
        @Valid @RequestBody AttendanceDtos.BulkAttendanceRequest request) {
        return ApiResponse.ok("Draft attendance saved", service.saveDraftRecords(id, request, currentUser.id()));
    }

    @DeleteMapping("/sessions/{sessionId}/records/{studentId}")
    public ApiResponse<Void> deleteRecord(@PathVariable Long sessionId, @PathVariable Long studentId) {
        service.deleteDraftRecord(sessionId, studentId, currentUser.id());
        return ApiResponse.ok("Draft attendance record removed");
    }

    @PostMapping("/sessions/{id}/submit")
    public ApiResponse<AttendanceDtos.SessionResponse> submit(@PathVariable Long id) {
        return ApiResponse.ok("Attendance submitted", service.submit(id, currentUser.id()));
    }

    @PostMapping("/sessions/{id}/lock")
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<AttendanceDtos.SessionResponse> lock(@PathVariable Long id) {
        return ApiResponse.ok("Attendance session locked", service.lock(id, currentUser.id()));
    }

    @PatchMapping("/records/{recordId}/correct")
    @PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
    public ApiResponse<AttendanceDtos.AttendanceRecordResponse> correct(@PathVariable Long recordId,
        @Valid @RequestBody AttendanceDtos.CorrectionRequest request) {
        return ApiResponse.ok("Attendance record corrected", service.correct(recordId, request, currentUser.id()));
    }

    @DeleteMapping("/sessions/{id}")
    public ApiResponse<Void> cancel(@PathVariable Long id) { service.cancel(id, currentUser.id()); return ApiResponse.ok("Attendance session cancelled"); }
}
