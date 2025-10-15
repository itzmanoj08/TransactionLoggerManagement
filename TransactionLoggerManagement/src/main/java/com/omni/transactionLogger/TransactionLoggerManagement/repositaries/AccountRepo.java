package com.omni.transactionLogger.TransactionLoggerManagement.repositaries;

import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.Option;
import java.util.Optional;

public interface AccountRepo  extends JpaRepository<Account,Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
}
