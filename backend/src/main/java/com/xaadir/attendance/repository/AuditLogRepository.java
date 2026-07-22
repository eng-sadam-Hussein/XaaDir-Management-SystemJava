package com.xaadir.attendance.repository;

import com.xaadir.attendance.domain.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    @Query("""
        select a
        from AuditLog a
        where (:tableName is null or a.tableName = :tableName)
          and (:entityId is null or a.entityId = :entityId)
          and (:performedBy is null or a.performedBy = :performedBy)
        """)
    Page<AuditLog> search(
            @Param("tableName") String tableName,
            @Param("entityId") Long entityId,
            @Param("performedBy") Long performedBy,
            Pageable pageable
    );
}