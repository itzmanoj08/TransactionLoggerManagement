package com.omni.transactionLogger.TransactionLoggerManagement.service;

import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionResponseDto;
import java.util.*;
import java.time.LocalDateTime;

public interface TransactionService {
    public TransactionResponseDto showTransaction(String accNumber, TransactionRequestDto request);
    List<TransactionResponseDto> getAllTransaction(String accNumber);
    List<TransactionResponseDto> findByAccountIdAndType(String accNumber, String type);
    List<TransactionResponseDto> getTransactionsByTime(String accNumber, LocalDateTime startTime, LocalDateTime endTime);

}
