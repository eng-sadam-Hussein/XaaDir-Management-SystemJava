package com.xaadir.attendance.dto;

import com.xaadir.attendance.domain.enums.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class AcademicDtos {
    private AcademicDtos() {}

    public record AcademicYearRequest(
        @NotBlank @Size(max = 30) String name,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        AcademicYearStatus status,
        boolean current
    ) {}

    public record AcademicYearResponse(Long id, String name, LocalDate startDate, LocalDate endDate,
        AcademicYearStatus status, boolean current, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

    public record TermRequest(
        @NotNull Long academicYearId,
        @NotBlank @Size(max = 50) String name,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        TermStatus status
    ) {}

    public record TermResponse(Long id, Long academicYearId, String academicYearName, String name,
        LocalDate startDate, LocalDate endDate, TermStatus status, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

    public record ClassroomRequest(
        @NotBlank @Size(max = 100) String className,
        @NotBlank @Size(max = 30) String section,
        @Size(max = 80) String level,
        @Size(max = 80) String room,
        @NotNull @Min(1) @Max(10000) Integer capacity,
        ClassroomStatus status
    ) {}

    public record ClassroomResponse(Long id, String className, String section, String level, String room,
        Integer capacity, ClassroomStatus status, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

    public record SubjectRequest(
        @NotBlank @Size(max = 30) String subjectCode,
        @NotBlank @Size(max = 120) String subjectName,
        @Size(max = 500) String description,
        SubjectStatus status
    ) {}

    public record SubjectResponse(Long id, String subjectCode, String subjectName, String description,
        SubjectStatus status, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
}
