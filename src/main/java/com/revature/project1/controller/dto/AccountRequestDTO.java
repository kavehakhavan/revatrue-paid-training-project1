package com.revature.project1.controller.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public class AccountRequestDTO {

    private Long accountId;

    @NotNull(message = "Balance is required")
    private BigDecimal balance;
    private List<Long> userIds;


    // Constructors
    public AccountRequestDTO() {
    }

    public AccountRequestDTO(List<Long> userIds, BigDecimal balance) {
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
