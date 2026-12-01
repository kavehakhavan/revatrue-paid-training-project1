
package com.revature.project1.controller.dto;

import java.math.BigDecimal;

public class AccountResponseDTO {

    private Long accountId;
    private Long accountNumber;
    private Double balance;

    // Constructors
    public AccountResponseDTO() {
    }

    public AccountResponseDTO(Long accountNumber, Double balance, Long accountId) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.accountId = accountId;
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
