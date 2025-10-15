package com.omni.transactionLogger.TransactionLoggerManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponseDto {

    private Long accountId;
    private String accountNumber;
    private String customerName;
    private Double balance;
    private String message;
}
