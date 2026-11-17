package com.yasin.bank_api.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "statements",
        uniqueConstraints = @UniqueConstraint(columnNames = {"account_id", "statement_month"}))
public class Statement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "statement_month", nullable = false, length = 7)
    private String statementMonth;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal moneyIn;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal moneyOut;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal net;

    @Column(nullable = false)
    private Long transactionCount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false)
    private Instant createdAt;

    protected Statement() {
    }

    public Statement(Long accountId, String statementMonth, BigDecimal moneyIn,
                     BigDecimal moneyOut, Long transactionCount, BigDecimal balance) {
        this.accountId = accountId;
        this.statementMonth = statementMonth;
        this.moneyIn = moneyIn;
        this.moneyOut = moneyOut;
        this.net = moneyIn.subtract(moneyOut);
        this.transactionCount = transactionCount;
        this.balance = balance;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public String getStatementMonth() { return statementMonth; }
    public BigDecimal getMoneyIn() { return moneyIn; }
    public BigDecimal getMoneyOut() { return moneyOut; }
    public BigDecimal getNet() { return net; }
    public Long getTransactionCount() { return transactionCount; }
    public BigDecimal getBalance() { return balance; }
    public Instant getCreatedAt() { return createdAt; }
}