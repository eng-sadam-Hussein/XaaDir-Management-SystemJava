package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.*;
import com.xaadir.attendance.domain.enums.RoleName;
import com.xaadir.attendance.dto.*;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class DtoMapper {
    private DtoMapper() {}

    public static UserDtos.UserResponse user(User u) {
        Set<RoleName> roles = u.getUserRoles().stream()
            .map(ur -> RoleName.valueOf(ur.getRole().getName()))
            .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        return new UserDtos.UserResponse(u.getId(), u.getFullName(), u.getUsername(), u.getEmail(), u.getPhone(),
            u.getStatus(), roles, u.getLastLoginAt(), u.getCreatedAt(), u.getUpdatedAt());
    }

    public static TeacherDtos.TeacherResponse teacher(Teacher t) {
        User u = t.getUser();
        return new TeacherDtos.TeacherResponse(t.getId(), u.getId(), u.getFullName(), u.getUsername(), u.getEmail(),
            u.getPhone(), t.getEmployeeNumber(), t.getSpecialization(), t.getHireDate(), t.getStatus(),
            t.getCreatedAt(), t.getUpdatedAt());
    }

    public static StudentDtos.StudentResponse student(Student s) {
        return new StudentDtos.StudentResponse(s.getId(), s.getAdmissionNumber(), s.getFullName(), s.getGender(),
            s.getDateOfBirth(), s.getEmail(), s.getPhone(), s.getGuardianName(), s.getGuardianPhone(), s.getAddress(),
            s.getAdmissionDate(), s.getStatus(), s.getCreatedAt(), s.getUpdatedAt());
    }

    public static AcademicDtos.AcademicYearResponse academicYear(AcademicYear a) {
        return new AcademicDtos.AcademicYearResponse(a.getId(), a.getName(), a.getStartDate(), a.getEndDate(),
            a.getStatus(), a.isCurrent(), a.getCreatedAt(), a.getUpdatedAt());
    }

    public static AcademicDtos.TermResponse term(Term t) {
        return new AcademicDtos.TermResponse(t.getId(), t.getAcademicYear().getId(), t.getAcademicYear().getName(),
            t.getName(), t.getStartDate(), t.getEndDate(), t.getStatus(), t.getCreatedAt(), t.getUpdatedAt());
    }

    public static AcademicDtos.ClassroomResponse classroom(Classroom c) {
        return new AcademicDtos.ClassroomResponse(c.getId(), c.getClassName(), c.getSection(), c.getLevel(), c.getRoom(),
            c.getCapacity(), c.getStatus(), c.getCreatedAt(), c.getUpdatedAt());
    }

    public static AcademicDtos.SubjectResponse subject(Subject s) {
        return new AcademicDtos.SubjectResponse(s.getId(), s.getSubjectCode(), s.getSubjectName(), s.getDescription(),
            s.getStatus(), s.getCreatedAt(), s.getUpdatedAt());
    }

    public static EnrollmentDtos.EnrollmentResponse enrollment(Enrollment e) {
        return new EnrollmentDtos.EnrollmentResponse(e.getId(), e.getStudent().getId(), e.getStudent().getAdmissionNumber(),
            e.getStudent().getFullName(), e.getClassroom().getId(), e.getClassroom().getClassName(), e.getClassroom().getSection(),
            e.getTerm().getId(), e.getTerm().getName(), e.getTerm().getAcademicYear().getName(), e.getEnrollmentDate(),
            e.getEndDate(), e.getStatus(), e.getCreatedBy() == null ? null : e.getCreatedBy().getId(), e.getCreatedAt(), e.getUpdatedAt());
    }

    public static AssignmentDtos.AssignmentResponse assignment(TeachingAssignment a) {
        return new AssignmentDtos.AssignmentResponse(a.getId(), a.getTeacher().getId(), a.getTeacher().getUser().getFullName(),
            a.getTeacher().getEmployeeNumber(), a.getClassroom().getId(), a.getClassroom().getClassName(), a.getClassroom().getSection(),
            a.getSubject().getId(), a.getSubject().getSubjectCode(), a.getSubject().getSubjectName(), a.getTerm().getId(),
            a.getTerm().getName(), a.getTerm().getAcademicYear().getName(), a.getEffectiveFrom(), a.getEffectiveTo(), a.getStatus(),
            a.getCreatedBy() == null ? null : a.getCreatedBy().getId(), a.getCreatedAt(), a.getUpdatedAt());
    }

    public static AttendanceDtos.AttendanceRecordResponse record(AttendanceRecord r) {
        return new AttendanceDtos.AttendanceRecordResponse(r.getId(), r.getStudent().getId(), r.getStudent().getAdmissionNumber(),
            r.getStudent().getFullName(), r.getAttendanceStatus(), r.getRemarks(), r.getMarkedBy().getId(),
            r.getMarkedBy().getFullName(), r.getMarkedAt(), r.getUpdatedAt());
    }

    public static AttendanceDtos.SessionResponse session(AttendanceSession s, List<AttendanceRecord> records) {
        TeachingAssignment a = s.getTeachingAssignment();
        List<AttendanceDtos.AttendanceRecordResponse> recordDtos = records == null ? null : records.stream()
            .sorted(Comparator.comparing(r -> r.getStudent().getFullName(), String.CASE_INSENSITIVE_ORDER))
            .map(DtoMapper::record).toList();
        return new AttendanceDtos.SessionResponse(s.getId(), a.getId(), a.getTeacher().getId(), a.getTeacher().getUser().getFullName(),
            a.getClassroom().getId(), a.getClassroom().getClassName(), a.getClassroom().getSection(), a.getSubject().getId(),
            a.getSubject().getSubjectCode(), a.getSubject().getSubjectName(), a.getTerm().getId(), a.getTerm().getName(),
            s.getSessionDate(), s.getStartTime(), s.getEndTime(), s.getLessonTopic(), s.getStatus(), s.getCreatedBy().getId(),
            s.getCreatedBy().getFullName(), s.getSubmittedAt(), s.getLockedAt(), s.getCreatedAt(), s.getUpdatedAt(), recordDtos);
    }
}
