package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.TeachingAssignment;
import com.xaadir.attendance.domain.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TeachingAssignmentRepository extends JpaRepository<TeachingAssignment, Long> {
    @EntityGraph(attributePaths = {"teacher", "teacher.user", "classroom", "subject", "term", "term.academicYear", "createdBy"})
    @Query("""
        select ta from TeachingAssignment ta
        where (:teacherId is null or ta.teacher.id=:teacherId)
          and (:classId is null or ta.classroom.id=:classId)
          and (:subjectId is null or ta.subject.id=:subjectId)
          and (:termId is null or ta.term.id=:termId)
          and (:status is null or ta.status=:status)
        """)
    Page<TeachingAssignment> search(@Param("teacherId") Long teacherId,
                                    @Param("classId") Long classId,
                                    @Param("subjectId") Long subjectId,
                                    @Param("termId") Long termId,
                                    @Param("status") AssignmentStatus status,
                                    Pageable pageable);

    @EntityGraph(attributePaths = {"teacher", "teacher.user", "classroom", "subject", "term", "term.academicYear"})
    List<TeachingAssignment> findByTeacher_User_IdAndStatus(Long userId, AssignmentStatus status);
}
