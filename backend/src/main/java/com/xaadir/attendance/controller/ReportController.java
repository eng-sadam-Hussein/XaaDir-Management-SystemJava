package com.xaadir.attendance.controller;

import com.xaadir.attendance.dto.AuditDtos;
import com.xaadir.attendance.dto.ReportDtos;
import com.xaadir.attendance.service.ReportService;
import com.xaadir.attendance.web.ApiResponse;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','ACADEMIC_OFFICER')")
public class ReportController {
    private final ReportService service;

    @GetMapping("/dashboard") public ApiResponse<ReportDtos.DashboardSummary> dashboard() { return ApiResponse.ok("Dashboard summary", service.dashboard()); }
    @GetMapping("/student-attendance") public ApiResponse<List<ReportDtos.StudentAttendanceSummary>> students(
        @RequestParam(required = false) Long studentId, @RequestParam(required = false) Long termId) {
        return ApiResponse.ok("Student attendance summary", service.studentSummary(studentId, termId));
    }
    @GetMapping("/daily-classes") public ApiResponse<List<ReportDtos.DailyClassSummary>> daily(
        @RequestParam(required = false) LocalDate dateFrom, @RequestParam(required = false) LocalDate dateTo,
        @RequestParam(required = false) Long classId) {
        return ApiResponse.ok("Daily class summary", service.dailyClassSummary(dateFrom, dateTo, classId));
    }
    @GetMapping("/attendance-details") public ApiResponse<List<ReportDtos.AttendanceDetail>> details(
        @RequestParam(required = false) LocalDate dateFrom, @RequestParam(required = false) LocalDate dateTo,
        @RequestParam(required = false) Long classId, @RequestParam(required = false) Long studentId,
        @RequestParam(required = false) Long subjectId) {
        return ApiResponse.ok("Attendance details", service.attendanceDetails(dateFrom, dateTo, classId, studentId, subjectId));
    }
    @GetMapping("/audit-logs") public ApiResponse<PageResponse<AuditDtos.AuditLogResponse>> audit(
        @RequestParam(required = false) String tableName, @RequestParam(required = false) Long entityId,
        @RequestParam(required = false) Long performedBy, @PageableDefault(size = 50, sort = "performedAt") Pageable pageable) {
        return ApiResponse.ok("Audit logs retrieved", service.auditLogs(tableName, entityId, performedBy, pageable));
    }
}
