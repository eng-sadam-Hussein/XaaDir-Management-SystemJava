package com.xaadir.attendance.service;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditContextService {
    private final EntityManager entityManager;

    public void set(Long userId, String reason) {
        entityManager.createNativeQuery("select set_config('app.current_user_id', :userId, true)")
            .setParameter("userId", userId == null ? "" : userId.toString())
            .getSingleResult();
        entityManager.createNativeQuery("select set_config('app.audit_reason', :reason, true)")
            .setParameter("reason", reason == null ? "" : reason)
            .getSingleResult();
    }
}
