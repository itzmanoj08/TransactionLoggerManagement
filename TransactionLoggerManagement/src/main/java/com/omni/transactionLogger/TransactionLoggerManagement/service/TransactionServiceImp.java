package com.omni.transactionLogger.TransactionLoggerManagement.service;


import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.TransactionResponseDto;
import com.omni.transactionLogger.TransactionLoggerManagement.entity.Account;
import com.omni.transactionLogger.TransactionLoggerManagement.entity.Transaction;
import com.omni.transactionLogger.TransactionLoggerManagement.exception.InsufficientBalanceException;
import com.omni.transactionLogger.TransactionLoggerManagement.exception.InvalidTransactionTypeException;
import com.omni.transactionLogger.TransactionLoggerManagement.repositaries.AccountRepo;
import com.omni.transactionLogger.TransactionLoggerManagement.repositaries.TransactionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TransactionServiceImp implements TransactionService{

    private final AccountRepo accountRepo;
    private final TransactionRepo transactionRepo;
    @Override
    public TransactionResponseDto showTransaction(String accNumber, TransactionRequestDto request) {
        Account account=accountRepo.findByAccountNumber(accNumber)
                .orElseThrow(()->new RuntimeException("Account not found"));

          if(request.getType().equals("WITHDRAWL") || request.getType().equals("withdral")){
              if (account.getBalance() <= 0) {
                  throw new InsufficientBalanceException("Please make a deposit before attempting a withdrawal");
              }
              if(account.getBalance() < request.getAmount()){
                  throw new InsufficientBalanceException("Insufficient balance for withdrawal");
              }
              account.setBalance(account.getBalance() - request.getAmount());
          } else if (request.getType().equals("DIPOSITE") || request.getType().equals("diposite")
                                                          || request.getType().equals("Diposite")) {
              account.setBalance(account.getBalance() + request.getAmount());
          }else {
              throw new InvalidTransactionTypeException("Invalid transaction type");
          }

        Transaction transaction=new Transaction();
          transaction.setAccount(account);
          transaction.setAmount(request.getAmount());
          transaction.setType(request.getType());
          transaction.setLocalDateTime(LocalDateTime.now());

          transactionRepo.save(transaction); // saving transaction
          accountRepo.save(account); //also saving account

        String msg= (request.getType().equals("DIPOSITE") || request.getType().equals("Diposite") ||
                    request.getType().equals("diposite")) ? "Deposit successful"
                                                          : "Withdrawal successful";
        TransactionResponseDto responseDto=new TransactionResponseDto();
        responseDto.setAmount(transaction.getAmount());
        responseDto.setType(transaction.getType());
        responseDto.setTime(transaction.getLocalDateTime());
        responseDto.setMessage(msg);
        return responseDto;
    }

    @Override
    public List<TransactionResponseDto> getAllTransaction(String accNumber) {
        Account account=accountRepo.findByAccountNumber(accNumber)
                .orElseThrow(()->new RuntimeException("Account not found"));
       return transactionRepo.findByaccountId(account.getId()).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public List<TransactionResponseDto> findByAccountIdAndType(String accNumber, String type) {
        Account account=accountRepo.findByAccountNumber(accNumber)
                                   .orElseThrow(()->new RuntimeException("Account not found"));
        return transactionRepo.findByAccountIdAndTypeIgnoreCase(account.getId(),type).stream().map(this::toDto).collect(Collectors.toList());
    }


    @Override
    public List<TransactionResponseDto> getTransactionsByTime(String accNumber, LocalDateTime startTime, LocalDateTime endTime) {
        Account account=accountRepo.findByAccountNumber(accNumber)
                .orElseThrow(()->new RuntimeException("Account not found"));
        return transactionRepo.findByAccountIdAndLocalDateTimeBetween(account.getId(),startTime,endTime).stream().map(this::toDto).collect(Collectors.toList());
    }

    private TransactionResponseDto toDto(Transaction transaction) {
        TransactionResponseDto dto = new TransactionResponseDto();
        dto.setMessage("Transaction fetched successfully");
        dto.setAmount(transaction.getAmount());
        dto.setType(transaction.getType());
        dto.setTime(transaction.getLocalDateTime());
        return dto;
    }
}
