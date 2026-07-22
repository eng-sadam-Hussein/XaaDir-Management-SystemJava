package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.Term;
import com.xaadir.attendance.domain.enums.TermStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TermRepository extends JpaRepository<Term, Long> {
    @EntityGraph(attributePaths = "academicYear")
    List<Term> findByAcademicYearIdOrderByStartDate(Long academicYearId);
    @EntityGraph(attributePaths = "academicYear")
    Optional<Term> findFirstByStatus(TermStatus status);
    Optional<Term> findFirstByAcademicYearIdAndStatus(Long academicYearId, TermStatus status);
}
