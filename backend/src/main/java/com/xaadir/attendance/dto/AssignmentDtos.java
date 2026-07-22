package com.xaadir.attendance.dto;

import com.xaadir.attendance.domain.enums.AssignmentStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class AssignmentDtos {
    private AssignmentDtos() {}

    public record AssignmentRequest(
        @NotNull Long teacherId,
        @NotNull Long classId,
        @NotNull Long subjectId,
        @NotNull Long termId,
        @NotNull LocalDate effectiveFrom,
        LocalDate effectiveTo,
        AssignmentStatus status
    ) {}

    public record AssignmentResponse(
        Long id, Long teacherId, String teacherName, String employeeNumber,
        Long classId, String className, String section,
        Long subjectId, String subjectCode, String subjectName,
        Long termId, String termName, String academicYearName,
        LocalDate effectiveFrom, LocalDate effectiveTo, AssignmentStatus status,
        Long createdById, OffsetDateTime createdAt, OffsetDateTime updatedAt
    ) {}
}
