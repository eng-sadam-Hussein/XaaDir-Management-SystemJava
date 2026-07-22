package com.xaadir.attendance.service;

import com.xaadir.attendance.domain.entity.AuditLog;
import com.xaadir.attendance.dto.AuditDtos;
import com.xaadir.attendance.dto.ReportDtos;
import com.xaadir.attendance.repository.AuditLogRepository;
import com.xaadir.attendance.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final JdbcTemplate jdbcTemplate;
    private final AuditLogRepository auditLogRepository;

    @Transactional(readOnly = true)
    public ReportDtos.DashboardSummary dashboard() {

        String sql = """
            select
              (select count(*)
                 from students
                where status = 'ACTIVE') active_students,

              (select count(*)
                 from teachers
                where status = 'ACTIVE') active_teachers,

              (select count(*)
                 from classes
                where status = 'ACTIVE') active_classes,

              (select count(*)
                 from subjects
                where status = 'ACTIVE') active_subjects,

              (select count(*)
                 from attendance_sessions
                where session_date = current_date
                  and status in ('SUBMITTED', 'LOCKED')) today_sessions,

              count(*) filter (
                  where d.attendance_status = 'PRESENT'
              ) today_present,

              count(*) filter (
                  where d.attendance_status = 'ABSENT'
              ) today_absent,

              count(*) filter (
                  where d.attendance_status = 'LATE'
              ) today_late,

              count(*) filter (
                  where d.attendance_status = 'EXCUSED'
              ) today_excused,

              round(
                  100.0 * count(*) filter (
                      where d.attendance_status = 'PRESENT'
                  ) / nullif(count(*), 0),
                  2
              ) today_percentage

            from v_attendance_details d

            where d.session_date = current_date
              and d.session_status in ('SUBMITTED', 'LOCKED')
            """;

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) -> new ReportDtos.DashboardSummary(
                        rs.getLong("active_students"),
                        rs.getLong("active_teachers"),
                        rs.getLong("active_classes"),
                        rs.getLong("active_subjects"),
                        rs.getLong("today_sessions"),
                        rs.getLong("today_present"),
                        rs.getLong("today_absent"),
                        rs.getLong("today_late"),
                        rs.getLong("today_excused"),
                        rs.getBigDecimal("today_percentage") == null
                                ? BigDecimal.ZERO
                                : rs.getBigDecimal("today_percentage")
                )
        );
    }

    @Transactional(readOnly = true)
    public List<ReportDtos.StudentAttendanceSummary> studentSummary(
            Long studentId,
            Long termId
    ) {

        StringBuilder sql = new StringBuilder(
                "select * from v_student_attendance_summary where 1=1"
        );

        List<Object> args = new ArrayList<>();

        if (studentId != null) {
            sql.append(" and student_id = ?");
            args.add(studentId);
        }

        if (termId != null) {
            sql.append(" and term_id = ?");
            args.add(termId);
        }

        sql.append(
                " order by student_name, academic_year_name, term_name"
        );

        return jdbcTemplate.query(
                sql.toString(),
                (rs, rowNum) -> new ReportDtos.StudentAttendanceSummary(
                        rs.getLong("student_id"),
                        rs.getString("admission_number"),
                        rs.getString("student_name"),
                        rs.getLong("academic_year_id"),
                        rs.getString("academic_year_name"),
                        rs.getLong("term_id"),
                        rs.getString("term_name"),
                        rs.getLong("total_sessions"),
                        rs.getLong("present_count"),
                        rs.getLong("absent_count"),
                        rs.getLong("late_count"),
                        rs.getLong("excused_count"),
                        rs.getBigDecimal("present_percentage")
                ),
                args.toArray()
        );
    }

    @Transactional(readOnly = true)
    public List<ReportDtos.DailyClassSummary> dailyClassSummary(
            LocalDate dateFrom,
            LocalDate dateTo,
            Long classId
    ) {

        StringBuilder sql = new StringBuilder(
                "select * from v_daily_class_attendance_summary where 1=1"
        );

        List<Object> args = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" and session_date >= ?");
            args.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" and session_date <= ?");
            args.add(Date.valueOf(dateTo));
        }

        if (classId != null) {
            sql.append(" and class_id = ?");
            args.add(classId);
        }

        sql.append(
                " order by session_date desc, class_name, subject_name"
        );

        return jdbcTemplate.query(
                sql.toString(),
                (rs, rowNum) -> new ReportDtos.DailyClassSummary(
                        rs.getDate("session_date").toLocalDate(),
                        rs.getLong("class_id"),
                        rs.getString("class_name"),
                        rs.getString("section"),
                        rs.getLong("subject_id"),
                        rs.getString("subject_name"),
                        rs.getLong("total_students"),
                        rs.getLong("present_count"),
                        rs.getLong("absent_count"),
                        rs.getLong("late_count"),
                        rs.getLong("excused_count"),
                        rs.getBigDecimal("present_percentage")
                ),
                args.toArray()
        );
    }

    @Transactional(readOnly = true)
    public List<ReportDtos.AttendanceDetail> attendanceDetails(
            LocalDate dateFrom,
            LocalDate dateTo,
            Long classId,
            Long studentId,
            Long subjectId
    ) {

        StringBuilder sql = new StringBuilder(
                "select * from v_attendance_details where 1=1"
        );

        List<Object> args = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" and session_date >= ?");
            args.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" and session_date <= ?");
            args.add(Date.valueOf(dateTo));
        }

        if (classId != null) {
            sql.append(" and class_id = ?");
            args.add(classId);
        }

        if (studentId != null) {
            sql.append(" and student_id = ?");
            args.add(studentId);
        }

        if (subjectId != null) {
            sql.append(" and subject_id = ?");
            args.add(subjectId);
        }

        sql.append(
                " order by session_date desc, start_time, student_name limit 5000"
        );

        return jdbcTemplate.query(
                sql.toString(),
                (rs, rowNum) -> new ReportDtos.AttendanceDetail(
                        rs.getLong("attendance_record_id"),
                        rs.getLong("attendance_session_id"),
                        rs.getDate("session_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getString("lesson_topic"),
                        rs.getString("session_status"),
                        rs.getString("attendance_status"),
                        rs.getString("remarks"),
                        rs.getLong("student_id"),
                        rs.getString("admission_number"),
                        rs.getString("student_name"),
                        rs.getLong("class_id"),
                        rs.getString("class_name"),
                        rs.getString("section"),
                        rs.getLong("subject_id"),
                        rs.getString("subject_code"),
                        rs.getString("subject_name"),
                        rs.getLong("teacher_id"),
                        rs.getString("teacher_name"),
                        rs.getLong("term_id"),
                        rs.getString("term_name"),
                        rs.getLong("academic_year_id"),
                        rs.getString("academic_year_name")
                ),
                args.toArray()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditDtos.AuditLogResponse> auditLogs(
            String tableName,
            Long entityId,
            Long performedBy,
            Pageable pageable
    ) {

        String normalizedTableName =
                tableName == null || tableName.isBlank()
                        ? null
                        : tableName.trim().toLowerCase(Locale.ROOT);

        return PageResponse.from(
                auditLogRepository.search(
                        normalizedTableName,
                        entityId,
                        performedBy,
                        pageable
                ),
                this::audit
        );
    }

    private AuditDtos.AuditLogResponse audit(AuditLog auditLog) {

        String clientAddress =
                auditLog.getClientAddress() == null
                        ? null
                        : auditLog.getClientAddress().getHostAddress();

        return new AuditDtos.AuditLogResponse(
                auditLog.getId(),
                auditLog.getTableName(),
                auditLog.getEntityId(),
                auditLog.getAction(),
                auditLog.getOldValues(),
                auditLog.getNewValues(),
                auditLog.getPerformedBy(),
                auditLog.getPerformedAt(),
                auditLog.getReason(),
                clientAddress
        );
    }
}