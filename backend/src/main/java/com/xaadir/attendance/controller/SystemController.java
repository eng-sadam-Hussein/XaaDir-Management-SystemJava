package com.xaadir.attendance.controller;

import com.xaadir.attendance.web.ApiResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {
    private final JdbcTemplate jdbcTemplate;
    public SystemController(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    @GetMapping("/database-health")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> result = jdbcTemplate.queryForMap("""
            select current_database() database, current_user database_user,
              (select count(*) from information_schema.tables where table_schema='public') tables,
              (select count(*) from information_schema.views where table_schema='public') views,
              (select count(distinct routine_name) from information_schema.routines where routine_schema='public') functions
            """);
        return ApiResponse.ok("Database health", result);
    }
}
