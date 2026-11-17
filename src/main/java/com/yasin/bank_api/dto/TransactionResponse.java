package com.yasin.bank_api.dto;

import com.yasin.bank_api.model.Transaction;
import com.yasin.bank_api.model.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(Long id, TransactionType type, BigDecimal amount, Instant createdAt) {

    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getAmount(), t.getCreatedAt());
    }
}