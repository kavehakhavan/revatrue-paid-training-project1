package com.revature.project1.controller.dto;

import java.math.BigDecimal;

public class AccountResponseDTO {

    private Long accountId;
    private String accountNumber;
    private BigDecimal balance;
    private String status;

    // Constructors
    public AccountResponseDTO() {
    }

    public AccountResponseDTO(String accountNumber,
                              BigDecimal balance,
                              Long accountId,
                              String status) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.accountId = accountId;
        this.status = status;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}