package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.Enrollment;
import com.xaadir.attendance.domain.enums.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    @EntityGraph(attributePaths = {"student", "classroom", "term", "term.academicYear", "createdBy"})
    @Query("""
        select e from Enrollment e
        where (:studentId is null or e.student.id=:studentId)
          and (:classId is null or e.classroom.id=:classId)
          and (:termId is null or e.term.id=:termId)
          and (:status is null or e.status=:status)
        """)
    Page<Enrollment> search(@Param("studentId") Long studentId,
                            @Param("classId") Long classId,
                            @Param("termId") Long termId,
                            @Param("status") EnrollmentStatus status,
                            Pageable pageable);

    @Query("""
        select e from Enrollment e join fetch e.student
        where e.classroom.id=:classId and e.term.id=:termId
          and e.status <> com.xaadir.attendance.domain.enums.EnrollmentStatus.CANCELLED
          and e.enrollmentDate <= :date
          and (e.endDate is null or e.endDate >= :date)
        order by e.student.fullName
        """)
    List<Enrollment> findEligible(@Param("classId") Long classId, @Param("termId") Long termId, @Param("date") LocalDate date);
}
