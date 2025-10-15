package com.omni.transactionLogger.TransactionLoggerManagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "transaction_service")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private double amount;

    @NotBlank(message = "Transaction type is required")
    @Pattern(regexp = "^(DIPOSITE|WITHDRAWL|diposite|Diposite|withdral|Withdral)$",
            message = "Transaction type must be DIPOSITE, WITHDRAWL, diposite, or withdral")
    private String type;
    private LocalDateTime localDateTime;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;
}
