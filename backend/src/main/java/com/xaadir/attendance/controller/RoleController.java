package com.xaadir.attendance.controller;

import com.xaadir.attendance.domain.enums.RoleName;
import com.xaadir.attendance.web.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<RoleName>> list() {
        return ApiResponse.ok("Roles retrieved", List.of(RoleName.values()));
    }
}
