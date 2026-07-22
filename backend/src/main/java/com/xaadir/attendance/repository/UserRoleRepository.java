package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.UserRole;
import com.xaadir.attendance.domain.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    List<UserRole> findByUser_Id(Long userId);
    void deleteByUser_Id(Long userId);
}
