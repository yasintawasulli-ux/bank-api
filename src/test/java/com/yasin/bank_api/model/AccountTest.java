package com.yasin.bank_api.model;

import com.yasin.bank_api.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    @Test
    void newAccountStartsWithZeroBalance() {
        Account account = new Account("Yasin");

        assertThat(account.getBalance()).isEqualByComparingTo("0");
    }

    @Test
    void depositIncreasesBalance() {
        Account account = new Account("Yasin");

        account.deposit(new BigDecimal("100.50"));

        assertThat(account.getBalance()).isEqualByComparingTo("100.50");
    }

    @Test
    void withdrawDecreasesBalance() {
        Account account = new Account("Yasin");
        account.deposit(new BigDecimal("100"));

        account.withdraw(new BigDecimal("30"));

        assertThat(account.getBalance()).isEqualByComparingTo("70");
    }

    @Test
    void withdrawExactBalanceLeavesZero() {
        Account account = new Account("Yasin");
        account.deposit(new BigDecimal("100"));

        account.withdraw(new BigDecimal("100"));

        assertThat(account.getBalance()).isEqualByComparingTo("0");
    }

    @Test
    void withdrawMoreThanBalanceThrowsAndKeepsBalance() {
        Account account = new Account("Yasin");
        account.deposit(new BigDecimal("50"));

        assertThatThrownBy(() -> account.withdraw(new BigDecimal("50.01")))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(account.getBalance()).isEqualByComparingTo("50");
    }
}