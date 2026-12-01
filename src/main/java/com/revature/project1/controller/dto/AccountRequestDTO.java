
package com.revature.project1.controller.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class AccountRequestDTO {

    private Long accountId;

    @NotNull(message = "Account number is required")
    private Long accountNumber;

    @NotNull(message = "Balance is required")
    private Double balance;

    // Constructors
    public AccountRequestDTO() {
    }

    public AccountRequestDTO(Long accountNumber, Double balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public AccountRequestDTO(Long accountId, Long accountNumber, Double balance) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    // Getters and Setters
    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }
}
