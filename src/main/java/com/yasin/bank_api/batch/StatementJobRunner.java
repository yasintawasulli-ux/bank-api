package com.yasin.bank_api.batch;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

@Component
public class StatementJobRunner {

    private final JobOperator jobOperator;
    private final Job monthlyStatementJob;

    public StatementJobRunner(JobOperator jobOperator, Job monthlyStatementJob) {
        this.jobOperator = jobOperator;
        this.monthlyStatementJob = monthlyStatementJob;
    }

    public BatchStatus run(YearMonth month) throws Exception {
        JobParameters parameters = new JobParametersBuilder()
                .addString("month", month.toString())
                .toJobParameters();

        JobExecution execution = jobOperator.start(monthlyStatementJob, parameters);
        return execution.getStatus();
    }
}