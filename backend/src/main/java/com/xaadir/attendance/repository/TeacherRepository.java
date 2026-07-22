package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.Teacher;
import com.xaadir.attendance.domain.enums.TeacherStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    @EntityGraph(attributePaths = "user")
    Optional<Teacher> findByUser_Id(Long userId);
    boolean existsByEmployeeNumberIgnoreCase(String employeeNumber);

    @EntityGraph(attributePaths = "user")
    @Query("""
        select t from Teacher t join t.user u
        where (:status is null or t.status = :status)
          and (:search is null or :search = '' or
               lower(u.fullName) like lower(concat('%', :search, '%')) or
               lower(t.employeeNumber) like lower(concat('%', :search, '%')) or
               lower(coalesce(t.specialization,'')) like lower(concat('%', :search, '%')))
        """)
    Page<Teacher> search(@Param("search") String search, @Param("status") TeacherStatus status, Pageable pageable);
}
