package com.yasin.bank_api.batch;

import com.yasin.bank_api.model.Account;
import com.yasin.bank_api.model.Statement;
import com.yasin.bank_api.repository.MonthlySummaryView;
import com.yasin.bank_api.repository.TransactionRepository;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.item.database.JpaPagingItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.infrastructure.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;

@Configuration
public class StatementJobConfig {

    // 1. READER: reads all accounts, 100 at a time
    @Bean
    public JpaPagingItemReader<Account> accountReader(EntityManagerFactory entityManagerFactory) {
        return new JpaPagingItemReaderBuilder<Account>()
                .name("accountReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT a FROM Account a ORDER BY a.id")
                .pageSize(100)
                .build();
    }

    // 2. PROCESSOR: turns one Account into one Statement
    @Bean
    @StepScope
    public ItemProcessor<Account, Statement> statementProcessor(
            TransactionRepository transactionRepository,
            @Value("#{jobParameters['month']}") String month) {

        YearMonth yearMonth = YearMonth.parse(month);
        Instant start = yearMonth.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = yearMonth.plusMonths(1).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        return account -> {
            MonthlySummaryView summary =
                    transactionRepository.monthlySummary(account.getId(), start, end);

            if (summary.getTransactionCount() == 0) {
                return null; // no activity this month: skip, no statement
            }

            return new Statement(
                    account.getId(),
                    month,
                    summary.getMoneyIn(),
                    summary.getMoneyOut(),
                    summary.getTransactionCount(),
                    account.getBalance());
        };
    }

    // 3. WRITER: saves the statements, one chunk at a time
    @Bean
    public JpaItemWriter<Statement> statementWriter(EntityManagerFactory entityManagerFactory) {
        return new JpaItemWriterBuilder<Statement>()
                .entityManagerFactory(entityManagerFactory)
                .build();
    }

    // STEP: reader -> processor -> writer, in chunks of 100
    @Bean
    public Step statementStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager,
                              JpaPagingItemReader<Account> accountReader,
                              ItemProcessor<Account, Statement> statementProcessor,
                              JpaItemWriter<Statement> statementWriter) {
        return new StepBuilder("statementStep", jobRepository)
                .<Account, Statement>chunk(100)
                .transactionManager(transactionManager)
                .reader(accountReader)
                .processor(statementProcessor)
                .writer(statementWriter)
                .build();
    }

    // JOB: the whole thing, which has one step
    @Bean
    public Job monthlyStatementJob(JobRepository jobRepository, Step statementStep) {
        return new JobBuilder("monthlyStatementJob", jobRepository)
                .start(statementStep)
                .build();
    }
}