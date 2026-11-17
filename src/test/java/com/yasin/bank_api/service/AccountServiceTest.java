package com.yasin.bank_api.service;

import com.yasin.bank_api.event.TransactionEvent;
import com.yasin.bank_api.exception.AccountNotFoundException;
import com.yasin.bank_api.exception.InsufficientFundsException;
import com.yasin.bank_api.model.Account;
import com.yasin.bank_api.model.Transaction;
import com.yasin.bank_api.repository.AccountRepository;
import com.yasin.bank_api.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private AccountService service;

    @Test
    void transferMovesMoneyAndRecordsTwoTransactions() {
        Account from = new Account("Yasin");
        from.deposit(new BigDecimal("100"));
        Account to = new Account("Sara");
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.transfer(1L, 2L, new BigDecimal("40"));

        assertThat(from.getBalance()).isEqualByComparingTo("60");
        assertThat(to.getBalance()).isEqualByComparingTo("40");
        verify(transactionRepository, times(2)).save(any(Transaction.class));
        verify(eventPublisher, times(2)).publishEvent(any(TransactionEvent.class));
    }

    @Test
    void transferWithInsufficientFundsChangesNothing() {
        Account from = new Account("Yasin");
        from.deposit(new BigDecimal("10"));
        Account to = new Account("Sara");
        when(accountRepository.findById(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> service.transfer(1L, 2L, new BigDecimal("40")))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(from.getBalance()).isEqualByComparingTo("10");
        assertThat(to.getBalance()).isEqualByComparingTo("0");
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transferToSameAccountIsRejected() {
        assertThatThrownBy(() -> service.transfer(1L, 1L, new BigDecimal("10")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Cannot transfer to the same account");

        verifyNoInteractions(accountRepository, transactionRepository);
    }

    @Test
    void depositToMissingAccountThrowsNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deposit(99L, new BigDecimal("10")))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessage("Account 99 not found");
    }
}