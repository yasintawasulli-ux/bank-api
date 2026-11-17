package com.yasin.bank_api.event;

import com.yasin.bank_api.model.AuditLog;
import com.yasin.bank_api.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AuditLogListener {

    private static final Logger log = LoggerFactory.getLogger(AuditLogListener.class);

    private final AuditLogRepository auditLogRepository;

    public AuditLogListener(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @KafkaListener(topics = KafkaConfig.TRANSACTION_TOPIC, groupId = "audit-service")
    public void onTransactionEvent(TransactionEvent event) {
        if (auditLogRepository.existsByTransactionId(event.transactionId())) {
            log.info("Transaction {} already audited, skipping duplicate", event.transactionId());
            return;
        }

        auditLogRepository.save(new AuditLog(
                event.transactionId(),
                event.accountId(),
                event.type().name(),
                event.amount(),
                event.balanceAfter(),
                event.occurredAt()));

        log.info("Audited {} of {} for account {}", event.type(), event.amount(), event.accountId());
    }
}