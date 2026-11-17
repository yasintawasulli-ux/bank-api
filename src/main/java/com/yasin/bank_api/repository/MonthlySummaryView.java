package com.yasin.bank_api.repository;

import java.math.BigDecimal;

public interface MonthlySummaryView {
    BigDecimal getMoneyIn();
    BigDecimal getMoneyOut();
    Long getTransactionCount();
}