package com.omni.transactionLogger.TransactionLoggerManagement.service;

import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountResponseDto;
import com.omni.transactionLogger.TransactionLoggerManagement.entity.Account;
import com.omni.transactionLogger.TransactionLoggerManagement.repositaries.AccountRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountServiceImp implements AccountService{

    private final AccountRepo repo;
    @Override
    public AccountResponseDto createAccount(AccountRequestDto dto) {

        //it will be check wether account is present or not
        Optional<Account> existingAccount = repo.findByAccountNumber(dto.getAccountNumber());
        if (existingAccount.isPresent()) {
            throw new RuntimeException("Account with number " + dto.getAccountNumber() + " already exists!");
        }
        Account account= new Account();
        account.setAccountNumber(dto.getAccountNumber());
        account.setCustomerName(dto.getCustomerName());
        account.setBalance(0.0);

        repo.save(account);

        AccountResponseDto response=new AccountResponseDto();
        response.setAccountId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setCustomerName(account.getCustomerName());
        response.setBalance(account.getBalance());
        response.setMessage("Account created successfully");
        return response;
    }

    @Override
    public AccountResponseDto getAccount(String accNumber) {
        Account account=repo.findByAccountNumber(accNumber)
                .orElseThrow(()->new RuntimeException("Account not found"));

        AccountResponseDto response = new AccountResponseDto();
        response.setAccountId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setCustomerName(account.getCustomerName());
        response.setBalance(account.getBalance());
        response.setMessage("Account details fetched successfully");
        return response;
    }
}
