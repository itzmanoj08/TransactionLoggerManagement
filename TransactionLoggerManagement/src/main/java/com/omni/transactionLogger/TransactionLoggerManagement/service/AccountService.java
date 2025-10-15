package com.omni.transactionLogger.TransactionLoggerManagement.service;

import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountResponseDto;

public interface AccountService {

    public AccountResponseDto createAccount(AccountRequestDto dto);
    public AccountResponseDto getAccount(String accNumber);


}
