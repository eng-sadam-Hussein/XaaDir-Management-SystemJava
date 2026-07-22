package com.xaadir.attendance.dto;

import java.time.OffsetDateTime;
import java.util.Map;

public final class AuditDtos {
    private AuditDtos() {}

    public record AuditLogResponse(Long id, String tableName, Long entityId, String action,
        Map<String, Object> oldValues, Map<String, Object> newValues, Long performedBy,
        OffsetDateTime performedAt, String reason, String clientAddress) {}
}
