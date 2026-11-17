package com.yasin.bank_api.service;

import com.yasin.bank_api.dto.MonthlySummaryResponse;
import com.yasin.bank_api.dto.TransactionResponse;
import com.yasin.bank_api.event.TransactionEvent;
import com.yasin.bank_api.exception.AccountNotFoundException;
import com.yasin.bank_api.model.Account;
import com.yasin.bank_api.model.Transaction;
import com.yasin.bank_api.model.TransactionType;
import com.yasin.bank_api.repository.AccountRepository;
import com.yasin.bank_api.repository.MonthlySummaryView;
import com.yasin.bank_api.repository.TransactionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ApplicationEventPublisher eventPublisher;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          ApplicationEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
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
        account.withdraw(amount);
        transactionRepository.save(new Transaction(account, TransactionType.WITHDRAWAL, amount));
        return account;
    }

    @Transactional
    public Account transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        Account from = findAccount(fromId);
        Account to = findAccount(toId);

        from.withdraw(amount);
        to.deposit(amount);

        transactionRepository.save(new Transaction(from, TransactionType.TRANSFER_OUT, amount));
        transactionRepository.save(new Transaction(to, TransactionType.TRANSFER_IN, amount));
        return from;
    }

    public List<TransactionResponse> getTransactions(Long id) {
        findAccount(id);
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(id)
                .stream()
                .map(TransactionResponse::from)
                .toList();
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

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    private void record(Account account, TransactionType type, BigDecimal amount) {
        Transaction transaction = transactionRepository.save(new Transaction(account, type, amount));
        eventPublisher.publishEvent(TransactionEvent.from(transaction));
    }



    @Transactional
    public int applyDailyInterest(BigDecimal annualRate) {
        BigDecimal dailyRate = annualRate.divide(BigDecimal.valueOf(365), 10, RoundingMode.HALF_EVEN);
        int count = 0;
        for (Account account : accountRepository.findAll()) {
            BigDecimal interest = account.applyInterest(dailyRate);
            if (interest.signum() > 0) {
                transactionRepository.save(new Transaction(account, TransactionType.INTEREST, interest));
                count++;
            }
        }
        return count;
    }


}