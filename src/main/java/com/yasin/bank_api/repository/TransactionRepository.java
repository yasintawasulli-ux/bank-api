package com.yasin.bank_api.repository;

import com.yasin.bank_api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    @Query(value = """
            SELECT
                COALESCE(SUM(CASE WHEN type IN ('DEPOSIT', 'TRANSFER_IN')     THEN amount ELSE 0 END), 0) AS "moneyIn",
                COALESCE(SUM(CASE WHEN type IN ('WITHDRAWAL', 'TRANSFER_OUT') THEN amount ELSE 0 END), 0) AS "moneyOut",
                COUNT(*) AS "transactionCount"
            FROM transactions
            WHERE account_id = :accountId
              AND created_at >= :start
              AND created_at <  :end
            """, nativeQuery = true)
    MonthlySummaryView monthlySummary(@Param("accountId") Long accountId,
                                      @Param("start") Instant start,
                                      @Param("end") Instant end);
}