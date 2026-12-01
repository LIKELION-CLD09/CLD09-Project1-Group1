package com.firstproject.accountbook.domain.transaction.repository;

import com.firstproject.accountbook.domain.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
