package com.yasin.bank_api.controller;

import com.yasin.bank_api.batch.StatementJobRunner;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/admin/statements")
public class StatementController {

    private final StatementJobRunner runner;

    public StatementController(StatementJobRunner runner) {
        this.runner = runner;
    }

    @PostMapping
    public String runStatementJob(@RequestParam YearMonth month) throws Exception {
        return "Statement job for " + month + " finished with status: " + runner.run(month);
    }
}