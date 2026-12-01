
package com.revature.project1.controller.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class AccountRequestDTO {

    private Long accountId;

    @NotNull(message = "Account number is required")
    private String accountNumber;

    @NotNull(message = "Balance is required")
    private BigDecimal balance;

    // Constructors
    public AccountRequestDTO() {
    }

    public AccountRequestDTO(String accountNumber, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    public AccountRequestDTO(Long accountId, String accountNumber, BigDecimal balance) {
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

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
