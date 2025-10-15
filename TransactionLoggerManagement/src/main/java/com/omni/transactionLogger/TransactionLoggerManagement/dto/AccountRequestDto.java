package com.omni.transactionLogger.TransactionLoggerManagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequestDto {

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "^[0-9]{6,10}$",
                       message = "Invalid account number. It must be 6–10 digits only.")
    private String accountNumber;

}
