package com.yasin.bank_api.repository;

import com.yasin.bank_api.model.Statement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatementRepository extends JpaRepository<Statement, Long> {
}