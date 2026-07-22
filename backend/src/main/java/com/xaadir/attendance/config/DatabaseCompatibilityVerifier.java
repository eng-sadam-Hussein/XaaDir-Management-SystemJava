package com.xaadir.attendance.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DatabaseCompatibilityVerifier implements ApplicationRunner {
    private static final Set<String> REQUIRED_TABLES = Set.of(
        "roles", "users", "user_roles", "teachers", "students", "academic_years", "terms",
        "classes", "subjects", "enrollments", "teaching_assignments", "attendance_sessions",
        "attendance_records", "audit_logs"
    );
    private static final Set<String> REQUIRED_VIEWS = Set.of(
        "v_teaching_assignment_details", "v_attendance_details", "v_student_attendance_summary",
        "v_daily_class_attendance_summary", "v_current_enrollments"
    );
    private static final Set<String> REQUIRED_FUNCTIONS = Set.of(
        "submit_attendance_session", "lock_attendance_session", "correct_attendance_record"
    );

    private final JdbcTemplate jdbcTemplate;

    @Value("${app.database.verify-on-startup:true}")
    private boolean verify;

    @Override
    public void run(ApplicationArguments args) {
        if (!verify) return;
        Set<String> tables = names("select table_name from information_schema.tables where table_schema='public'");
        Set<String> views = names("select table_name from information_schema.views where table_schema='public'");
        Set<String> functions = names("select routine_name from information_schema.routines where routine_schema='public'");
        assertPresent("tables", REQUIRED_TABLES, tables);
        assertPresent("views", REQUIRED_VIEWS, views);
        assertPresent("functions", REQUIRED_FUNCTIONS, functions);
    }

    private Set<String> names(String sql) {
        List<String> names = jdbcTemplate.queryForList(sql, String.class);
        return names.stream().collect(Collectors.toSet());
    }

    private void assertPresent(String type, Set<String> required, Set<String> actual) {
        Set<String> missing = required.stream().filter(name -> !actual.contains(name)).collect(Collectors.toSet());
        if (!missing.isEmpty()) {
            throw new IllegalStateException("XaaDir database is incompatible. Missing " + type + ": " + missing);
        }
    }
}
