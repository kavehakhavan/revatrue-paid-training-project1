
package com.revature.project1.controller.dto;

import java.math.BigDecimal;

public class TransactionRequestDTO {

    private Long accountId;
    private String transactionType;
    private BigDecimal amount;
    private Long userId;
    private Long toAccountId;


    public TransactionRequestDTO() {
    }

    public TransactionRequestDTO(Long accountId, String transactionType, BigDecimal amount, Long userId) {
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.userId = userId;
    }

    public TransactionRequestDTO(Long accountId, String transactionType, BigDecimal amount, Long userId, Long toAccountId) {
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.userId = userId;
        this.toAccountId = toAccountId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }
}
