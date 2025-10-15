package com.omni.transactionLogger.TransactionLoggerManagement.controller;

import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountRequestDto;
import com.omni.transactionLogger.TransactionLoggerManagement.dto.AccountResponseDto;
import com.omni.transactionLogger.TransactionLoggerManagement.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {


    private final AccountService accountService;

    @PostMapping("/createAccount")
    public ResponseEntity<AccountResponseDto> createAccount(@Valid @RequestBody AccountRequestDto accDto){
        AccountResponseDto responseDto=accountService.createAccount(accDto);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }
    @GetMapping("/getAccount/{accNumber}")
    public ResponseEntity<AccountResponseDto> getACcount(@PathVariable String accNumber){
        AccountResponseDto responseDto=accountService.getAccount(accNumber);
        return new ResponseEntity<>(responseDto, HttpStatus.OK);
    }

}
