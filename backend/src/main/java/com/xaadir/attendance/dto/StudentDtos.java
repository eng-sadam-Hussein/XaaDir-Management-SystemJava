package com.xaadir.attendance.dto;

import com.xaadir.attendance.domain.enums.Gender;
import com.xaadir.attendance.domain.enums.StudentStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class StudentDtos {
    private StudentDtos() {}

    public record StudentRequest(
        @NotBlank @Size(max = 50) String admissionNumber,
        @NotBlank @Size(max = 150) String fullName,
        @NotNull Gender gender,
        @Past LocalDate dateOfBirth,
        @Email @Size(max = 150) String email,
        @Size(max = 30) String phone,
        @Size(max = 150) String guardianName,
        @Size(max = 30) String guardianPhone,
        @Size(max = 255) String address,
        @NotNull @PastOrPresent LocalDate admissionDate,
        StudentStatus status
    ) {}

    public record StudentResponse(
        Long id, String admissionNumber, String fullName, Gender gender, LocalDate dateOfBirth,
        String email, String phone, String guardianName, String guardianPhone, String address,
        LocalDate admissionDate, StudentStatus status, OffsetDateTime createdAt, OffsetDateTime updatedAt
    ) {}
}
