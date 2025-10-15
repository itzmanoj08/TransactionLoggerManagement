package com.omni.transactionLogger.TransactionLoggerManagement.controller;

import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionResponseDto;
import com.omni.transactionLogger.TransactionLoggerManagement.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/diposite/{accNumber}")
    public TransactionResponseDto showTransaction(@PathVariable String accNumber, @Valid @RequestBody TransactionRequestDto dto){
        return transactionService.showTransaction(accNumber,dto);
    }

    @GetMapping("/allTransactions/{accNum}")
    public List<TransactionResponseDto> getAllTransactions(@PathVariable String accNum){
        return transactionService.getAllTransaction(accNum);
    }

    @GetMapping("/dHistory/{accNum}")
    public List<TransactionResponseDto> getDipositHistory(@PathVariable String accNum){
        return transactionService.findByAccountIdAndType(accNum,"DIPOSITE");
    }
    @GetMapping("/wHistory/{accNum}")
    public List<TransactionResponseDto> getWithdrawlHistory(@PathVariable String accNum){
        return transactionService.findByAccountIdAndType(accNum,"WITHDRAWL");
    }
    @GetMapping("/getByTime/{accountNumber}")
    public List<TransactionResponseDto> getTransactionsByDate(
            @PathVariable String accountNumber,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return transactionService.getTransactionsByTime(accountNumber, start, end);
    }
}
