package com.revature.project1.controller.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public class AccountRequestDTO {

    private Long accountId;

    private String accountNumber;

    @NotNull(message = "Balance is required")
    private BigDecimal balance;

    private List<Long> userIds;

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

    public AccountRequestDTO(List<Long> userIds, BigDecimal balance, String accountNumber) {
        this.userIds = userIds;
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

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }
}
