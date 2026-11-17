package com.yasin.bank_api.repository;

import com.yasin.bank_api.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    boolean existsByTransactionId(Long transactionId);
}