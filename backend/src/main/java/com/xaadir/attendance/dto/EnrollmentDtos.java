package com.xaadir.attendance.dto;

import com.xaadir.attendance.domain.enums.EnrollmentStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class EnrollmentDtos {
    private EnrollmentDtos() {}

    public record EnrollmentRequest(
        @NotNull Long studentId,
        @NotNull Long classId,
        @NotNull Long termId,
        @NotNull LocalDate enrollmentDate,
        LocalDate endDate,
        EnrollmentStatus status
    ) {}

    public record EnrollmentResponse(
        Long id, Long studentId, String admissionNumber, String studentName,
        Long classId, String className, String section,
        Long termId, String termName, String academicYearName,
        LocalDate enrollmentDate, LocalDate endDate, EnrollmentStatus status,
        Long createdById, OffsetDateTime createdAt, OffsetDateTime updatedAt
    ) {}
}
