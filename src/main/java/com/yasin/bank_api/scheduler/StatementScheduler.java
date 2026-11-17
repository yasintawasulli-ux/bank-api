package com.yasin.bank_api.scheduler;

import com.yasin.bank_api.batch.StatementJobRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.launch.JobInstanceAlreadyCompleteException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.time.ZoneOffset;

@Component
public class StatementScheduler {

    private static final Logger log = LoggerFactory.getLogger(StatementScheduler.class);

    private final StatementJobRunner runner;

    public StatementScheduler(StatementJobRunner runner) {
        this.runner = runner;
    }

    @Scheduled(cron = "${bank.statements.cron}")
    public void createLastMonthStatements() {
        YearMonth lastMonth = YearMonth.now(ZoneOffset.UTC).minusMonths(1);
        log.info("Starting statement job for {}", lastMonth);
        try {
            log.info("Statement job for {} finished with status {}", lastMonth, runner.run(lastMonth));
        } catch (JobInstanceAlreadyCompleteException e) {
            log.info("Statements for {} were already created, skipping", lastMonth);
        } catch (Exception e) {
            log.error("Statement job for {} failed", lastMonth, e);
        }
    }
}