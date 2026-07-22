package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {
    boolean existsByNameIgnoreCase(String name);
    Optional<AcademicYear> findByCurrentTrue();
}
