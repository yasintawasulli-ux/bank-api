package com.yasin.bank_api.model;

import com.yasin.bank_api.exception.InsufficientFundsException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ownerName;

    private BigDecimal balance = BigDecimal.ZERO;

    public Long getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public BigDecimal getBalance() { return balance; }


    protected Account() {
    }

    public Account(String ownerName) {
        this.ownerName = ownerName;
    }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
        balance = balance.subtract(amount);
    }

    public BigDecimal applyInterest(BigDecimal dailyRate) {
        BigDecimal interest = balance.multiply(dailyRate).setScale(2, RoundingMode.HALF_EVEN);
        balance = balance.add(interest);
        return interest;
    }



}