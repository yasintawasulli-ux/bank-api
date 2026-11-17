package com.yasin.bank_api.scheduler;

import com.yasin.bank_api.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class InterestScheduler {

    private static final Logger log = LoggerFactory.getLogger(InterestScheduler.class);

    private final AccountService service;
    private final BigDecimal annualRate;

    public InterestScheduler(AccountService service,
                             @Value("${bank.interest.annual-rate}") BigDecimal annualRate) {
        this.service = service;
        this.annualRate = annualRate;
    }

    @Scheduled(cron = "${bank.interest.cron}")
    public void applyInterest() {
        int count = service.applyDailyInterest(annualRate);
        log.info("Applied daily interest to {} accounts", count);
    }
}