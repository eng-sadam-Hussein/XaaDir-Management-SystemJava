package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    @EntityGraph(attributePaths = {"student", "markedBy"})
    List<AttendanceRecord> findByAttendanceSession_IdOrderByStudent_FullName(Long sessionId);

    Optional<AttendanceRecord> findByAttendanceSession_IdAndStudent_Id(Long sessionId, Long studentId);

    @Query(value = "SELECT * FROM correct_attendance_record(:recordId, :status, :remarks, :userId, :reason)", nativeQuery = true)
    AttendanceRecord correct(@Param("recordId") Long recordId,
                             @Param("status") String status,
                             @Param("remarks") String remarks,
                             @Param("userId") Long userId,
                             @Param("reason") String reason);
}
