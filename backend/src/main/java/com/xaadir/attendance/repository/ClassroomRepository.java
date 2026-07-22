package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.Classroom;
import com.xaadir.attendance.domain.enums.ClassroomStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
    boolean existsByClassNameIgnoreCaseAndSectionIgnoreCase(String className, String section);

    @Query("""
        select c from Classroom c
        where (:status is null or c.status = :status)
          and (:search is null or :search = '' or
               lower(c.className) like lower(concat('%', :search, '%')) or
               lower(c.section) like lower(concat('%', :search, '%')) or
               lower(coalesce(c.level,'')) like lower(concat('%', :search, '%')))
        """)
    Page<Classroom> search(@Param("search") String search, @Param("status") ClassroomStatus status, Pageable pageable);
}
