package com.xaadir.attendance.dto;

import com.xaadir.attendance.domain.enums.TeacherStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class TeacherDtos {
    private TeacherDtos() {}

    public record TeacherCreateRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Size(max = 80) String username,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @Size(max = 30) String phone,
        @NotBlank @Size(max = 50) String employeeNumber,
        @Size(max = 150) String specialization,
        LocalDate hireDate
    ) {}

    public record TeacherUpdateRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Email @Size(max = 150) String email,
        @Size(max = 30) String phone,
        @NotBlank @Size(max = 50) String employeeNumber,
        @Size(max = 150) String specialization,
        LocalDate hireDate,
        TeacherStatus status
    ) {}

    public record TeacherResponse(
        Long id, Long userId, String fullName, String username, String email, String phone,
        String employeeNumber, String specialization, LocalDate hireDate, TeacherStatus status,
        OffsetDateTime createdAt, OffsetDateTime updatedAt
    ) {}
}
