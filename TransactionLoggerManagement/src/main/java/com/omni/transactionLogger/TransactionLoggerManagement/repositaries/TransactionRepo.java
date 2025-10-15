package com.omni.transactionLogger.TransactionLoggerManagement.repositaries;

import com.omni.transactionLogger.TransactionLoggerManagement.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepo extends JpaRepository<Transaction,Long> {
    List<Transaction> findByaccountId(Long id);
    List<Transaction> findByAccountIdAndTypeIgnoreCase(Long accountId, String type);
    List<Transaction> findByAccountIdAndLocalDateTimeBetween(Long id, LocalDateTime start, LocalDateTime end);
}
