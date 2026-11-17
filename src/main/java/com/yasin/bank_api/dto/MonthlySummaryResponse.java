package com.yasin.bank_api.dto;

import java.math.BigDecimal;

public record MonthlySummaryResponse(
        Long accountId,
        String month,
        BigDecimal moneyIn,
        BigDecimal moneyOut,
        BigDecimal net,
        Long transactionCount) {
}