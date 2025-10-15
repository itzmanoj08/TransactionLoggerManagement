package com.omni.transactionLogger.TransactionLoggerManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponseDto {

    private String message;
    private Double amount;
    private String type;
    private LocalDateTime time;

}
