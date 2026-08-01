package com.bank.transaction.service.repository;

import com.bank.transaction.service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByFromAccountNumber(String fromAccountNumber);
    List<Transaction> findByToAccountNumber(String toAccountNumber);
    List<Transaction> findAll();
}
