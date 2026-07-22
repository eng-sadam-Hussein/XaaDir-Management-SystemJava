package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.Student;
import com.xaadir.attendance.domain.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByAdmissionNumberIgnoreCase(String admissionNumber);
    boolean existsByEmailIgnoreCase(String email);

    @Query("""
        select s from Student s
        where (:status is null or s.status = :status)
          and (:search is null or :search = '' or
               lower(s.fullName) like lower(concat('%', :search, '%')) or
               lower(s.admissionNumber) like lower(concat('%', :search, '%')) or
               lower(coalesce(s.guardianName,'')) like lower(concat('%', :search, '%')))
        """)
    Page<Student> search(@Param("search") String search, @Param("status") StudentStatus status, Pageable pageable);
}
