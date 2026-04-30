package com.neobank.repository;

import com.neobank.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountIdOrderByTransactionDateDesc(Long accountId);

    Page<Transaction> findByAccountIdOrderByTransactionDateDesc(Long accountId, Pageable pageable);

    List<Transaction> findByAccountId(Long accountId);
}
