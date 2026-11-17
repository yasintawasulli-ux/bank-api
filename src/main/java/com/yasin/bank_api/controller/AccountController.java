package com.yasin.bank_api.controller;

import com.yasin.bank_api.dto.*;
import com.yasin.bank_api.model.Account;
import com.yasin.bank_api.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @GetMapping
    public List<Account> getAll() {
        return service.findAll();
    }

    @PostMapping
    public Account create(@RequestBody CreateAccountRequest request) {
        return service.create(request.ownerName());
    }

    @PostMapping("/{id}/deposit")
    public Account deposit(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return service.deposit(id, request.amount());
    }

    @PostMapping("/{id}/withdraw")
    public Account withdraw(@PathVariable Long id, @Valid @RequestBody AmountRequest request) {
        return service.withdraw(id, request.amount());
    }

    @PostMapping("/{id}/transfer")
    public Account transfer(@PathVariable Long id, @Valid @RequestBody TransferRequest request) {
        return service.transfer(id, request.toAccountId(), request.amount());
    }

    @GetMapping("/{id}/summary")
    public MonthlySummaryResponse getMonthlySummary(@PathVariable Long id, @RequestParam YearMonth month) {
        return service.getMonthlySummary(id, month);
    }



    @GetMapping("/{id}/transactions")
    public List<TransactionResponse> getTransactions(@PathVariable Long id) {
        return service.getTransactions(id);
    }
}