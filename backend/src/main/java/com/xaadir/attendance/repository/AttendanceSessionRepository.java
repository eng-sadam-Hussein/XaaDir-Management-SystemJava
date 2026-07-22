package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.AttendanceSession;
import com.xaadir.attendance.domain.enums.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    @EntityGraph(attributePaths = {"teachingAssignment", "teachingAssignment.teacher", "teachingAssignment.teacher.user",
        "teachingAssignment.classroom", "teachingAssignment.subject", "teachingAssignment.term", "createdBy"})
    @Query("select s from AttendanceSession s where s.id=:id")
    Optional<AttendanceSession> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"teachingAssignment", "teachingAssignment.teacher", "teachingAssignment.teacher.user",
        "teachingAssignment.classroom", "teachingAssignment.subject", "teachingAssignment.term", "createdBy"})
    @Query("""
        select s from AttendanceSession s
        where (:assignmentId is null or s.teachingAssignment.id=:assignmentId)
          and (:teacherUserId is null or s.teachingAssignment.teacher.user.id=:teacherUserId)
          and (:dateFrom is null or s.sessionDate >= :dateFrom)
          and (:dateTo is null or s.sessionDate <= :dateTo)
          and (:status is null or s.status=:status)
        """)
    Page<AttendanceSession> search(@Param("assignmentId") Long assignmentId,
                                   @Param("teacherUserId") Long teacherUserId,
                                   @Param("dateFrom") LocalDate dateFrom,
                                   @Param("dateTo") LocalDate dateTo,
                                   @Param("status") SessionStatus status,
                                   Pageable pageable);

    @Query(value = "SELECT * FROM submit_attendance_session(:sessionId, :userId)", nativeQuery = true)
    AttendanceSession submit(@Param("sessionId") Long sessionId, @Param("userId") Long userId);

    @Query(value = "SELECT * FROM lock_attendance_session(:sessionId, :userId)", nativeQuery = true)
    AttendanceSession lock(@Param("sessionId") Long sessionId, @Param("userId") Long userId);
}
