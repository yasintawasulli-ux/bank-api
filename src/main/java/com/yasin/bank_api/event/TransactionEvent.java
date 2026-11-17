package com.yasin.bank_api.event;

import com.yasin.bank_api.model.Transaction;
import com.yasin.bank_api.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionEvent(
        Long transactionId,
        Long accountId,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        Instant occurredAt) {

    public static TransactionEvent from(Transaction t) {
        return new TransactionEvent(
                t.getId(),
                t.getAccount().getId(),
                t.getType(),
                t.getAmount(),
                t.getAccount().getBalance(),
                t.getCreatedAt());
    }
}