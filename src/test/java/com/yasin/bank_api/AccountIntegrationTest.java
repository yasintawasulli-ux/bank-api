package com.yasin.bank_api;

import com.yasin.bank_api.dto.MonthlySummaryResponse;
import com.yasin.bank_api.model.Account;
import com.yasin.bank_api.repository.AccountRepository;
import com.yasin.bank_api.repository.AuditLogRepository;
import com.yasin.bank_api.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.YearMonth;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = {
        "bank.interest.cron=-",
        "bank.statements.cron=-"
})
@Import(TestcontainersConfig.class)
class AccountIntegrationTest {

    @Autowired
    private AccountService service;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void transferIsSavedAndShowsUpInMonthlySummary() {
        Account yasin = service.create("Yasin");
        Account sara = service.create("Sara");

        service.deposit(yasin.getId(), new BigDecimal("100"));
        service.transfer(yasin.getId(), sara.getId(), new BigDecimal("40"));

        Account yasinFromDb = accountRepository.findById(yasin.getId()).orElseThrow();
        Account saraFromDb = accountRepository.findById(sara.getId()).orElseThrow();
        assertThat(yasinFromDb.getBalance()).isEqualByComparingTo("60");
        assertThat(saraFromDb.getBalance()).isEqualByComparingTo("40");

        MonthlySummaryResponse summary =
                service.getMonthlySummary(yasin.getId(), YearMonth.now(ZoneOffset.UTC));
        assertThat(summary.moneyIn()).isEqualByComparingTo("100");
        assertThat(summary.moneyOut()).isEqualByComparingTo("40");
        assertThat(summary.net()).isEqualByComparingTo("60");
        assertThat(summary.transactionCount()).isEqualTo(2);
    }

    @Test
    void depositIsAuditedThroughKafka() {
        Account account = service.create("Audit Test");

        service.deposit(account.getId(), new BigDecimal("75"));

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                assertThat(auditLogRepository.findAll())
                        .anySatisfy(entry -> {
                            assertThat(entry.getAccountId()).isEqualTo(account.getId());
                            assertThat(entry.getType()).isEqualTo("DEPOSIT");
                            assertThat(entry.getAmount()).isEqualByComparingTo("75");
                        }));
    }



}