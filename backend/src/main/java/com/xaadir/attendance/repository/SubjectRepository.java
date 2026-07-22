package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.Subject;
import com.xaadir.attendance.domain.enums.SubjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    boolean existsBySubjectCodeIgnoreCase(String subjectCode);

    @Query("""
        select s from Subject s
        where (:status is null or s.status = :status)
          and (:search is null or :search = '' or
               lower(s.subjectName) like lower(concat('%', :search, '%')) or
               lower(s.subjectCode) like lower(concat('%', :search, '%')))
        """)
    Page<Subject> search(@Param("search") String search, @Param("status") SubjectStatus status, Pageable pageable);
}
