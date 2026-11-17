package com.yasin.bank_api.service;

import com.yasin.bank_api.dto.MonthlySummaryResponse;
import com.yasin.bank_api.dto.TransactionResponse;
import com.yasin.bank_api.model.Account;
import com.yasin.bank_api.model.Transaction;
import com.yasin.bank_api.model.TransactionType;
import com.yasin.bank_api.repository.AccountRepository;
import com.yasin.bank_api.repository.MonthlySummaryView;
import com.yasin.bank_api.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    public Account create(String ownerName) {
        return accountRepository.save(new Account(ownerName));
    }

    @Transactional
    public Account deposit(Long id, BigDecimal amount) {
        Account account = findAccount(id);
        account.deposit(amount);
        transactionRepository.save(new Transaction(account, TransactionType.DEPOSIT, amount));
        return account;
    }

    @Transactional
    public Account withdraw(Long id, BigDecimal amount) {
        Account account = findAccount(id);
        try {
            account.withdraw(amount);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        transactionRepository.save(new Transaction(account, TransactionType.WITHDRAWAL, amount));
        return account;
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    public List<TransactionResponse> getTransactions(Long id) {
        findAccount(id);
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(id)
                .stream()
                .map(TransactionResponse::from)
                .toList();
    }
    @Transactional
    public Account transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot transfer to the same account");
        }
        Account from = findAccount(fromId);
        Account to = findAccount(toId);

        try {
            from.withdraw(amount);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        to.deposit(amount);

        transactionRepository.save(new Transaction(from, TransactionType.TRANSFER_OUT, amount));
        transactionRepository.save(new Transaction(to, TransactionType.TRANSFER_IN, amount));
        return from;
    }


    public MonthlySummaryResponse getMonthlySummary(Long id, YearMonth month) {
        findAccount(id);

        Instant start = month.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = month.plusMonths(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        MonthlySummaryView view = transactionRepository.monthlySummary(id, start, end);

        return new MonthlySummaryResponse(
                id,
                month.toString(),
                view.getMoneyIn(),
                view.getMoneyOut(),
                view.getMoneyIn().subtract(view.getMoneyOut()),
                view.getTransactionCount());
    }





}