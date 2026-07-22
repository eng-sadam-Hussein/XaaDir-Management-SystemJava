package com.xaadir.attendance.dto;

import com.xaadir.attendance.domain.enums.AttendanceStatus;
import com.xaadir.attendance.domain.enums.SessionStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

public final class AttendanceDtos {
    private AttendanceDtos() {}

    public record SessionCreateRequest(
        @NotNull Long teachingAssignmentId,
        @NotNull LocalDate sessionDate,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @Size(max = 255) String lessonTopic
    ) {}

    public record SessionUpdateRequest(
        @NotNull LocalDate sessionDate,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @Size(max = 255) String lessonTopic
    ) {}

    public record RecordItem(
        @NotNull Long studentId,
        @NotNull AttendanceStatus attendanceStatus,
        @Size(max = 500) String remarks
    ) {}

    public record BulkAttendanceRequest(@NotEmpty List<@Valid RecordItem> records) {}

    public record CorrectionRequest(
        @NotNull AttendanceStatus attendanceStatus,
        @Size(max = 500) String remarks,
        @NotBlank @Size(max = 500) String reason
    ) {}

    public record EligibleStudentResponse(Long studentId, String admissionNumber, String fullName,
        AttendanceStatus currentStatus, String currentRemarks) {}

    public record AttendanceRecordResponse(Long id, Long studentId, String admissionNumber, String studentName,
        AttendanceStatus attendanceStatus, String remarks, Long markedById, String markedByName,
        OffsetDateTime markedAt, OffsetDateTime updatedAt) {}

    public record SessionResponse(
        Long id, Long assignmentId, Long teacherId, String teacherName,
        Long classId, String className, String section,
        Long subjectId, String subjectCode, String subjectName,
        Long termId, String termName,
        LocalDate sessionDate, LocalTime startTime, LocalTime endTime, String lessonTopic,
        SessionStatus status, Long createdById, String createdByName,
        OffsetDateTime submittedAt, OffsetDateTime lockedAt,
        OffsetDateTime createdAt, OffsetDateTime updatedAt,
        List<AttendanceRecordResponse> records
    ) {}
}
