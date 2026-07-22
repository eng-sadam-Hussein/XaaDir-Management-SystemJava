package com.xaadir.attendance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public final class ReportDtos {
    private ReportDtos() {}

    public record DashboardSummary(
        long activeStudents, long activeTeachers, long activeClasses, long activeSubjects,
        long todaySessions, long todayPresent, long todayAbsent, long todayLate, long todayExcused,
        BigDecimal todayPresentPercentage
    ) {}

    public record StudentAttendanceSummary(
        Long studentId, String admissionNumber, String studentName,
        Long academicYearId, String academicYearName, Long termId, String termName,
        long totalSessions, long presentCount, long absentCount, long lateCount, long excusedCount,
        BigDecimal presentPercentage
    ) {}

    public record DailyClassSummary(
        LocalDate sessionDate, Long classId, String className, String section,
        Long subjectId, String subjectName, long totalStudents, long presentCount,
        long absentCount, long lateCount, long excusedCount, BigDecimal presentPercentage
    ) {}

    public record AttendanceDetail(
        Long attendanceRecordId, Long attendanceSessionId, LocalDate sessionDate,
        LocalTime startTime, LocalTime endTime, String lessonTopic, String sessionStatus,
        String attendanceStatus, String remarks, Long studentId, String admissionNumber,
        String studentName, Long classId, String className, String section,
        Long subjectId, String subjectCode, String subjectName, Long teacherId, String teacherName,
        Long termId, String termName, Long academicYearId, String academicYearName
    ) {}
}
