
package com.revature.project1.controller.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class TransactionResponseDTO {

    private Long transactionId;
    private String accountNumber;
    private Long accountId;
    private String transactionType;
    private BigDecimal amount;
    private Long userId;
    private OffsetDateTime transactionTimestamp;
    private Long toAccountId;

    public TransactionResponseDTO() {
    }

    public TransactionResponseDTO(Long transactionId,
                                  String accountNumber,
                                  Long accountId,
                                  String transactionType,
                                  BigDecimal amount,
                                  Long userId,
                                  OffsetDateTime transactionTimestamp) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.userId = userId;
        this.transactionTimestamp = transactionTimestamp;
    }

    public TransactionResponseDTO(Long transactionId, String accountNumber, Long accountId, String transactionType, BigDecimal amount, Long userId, OffsetDateTime transactionTimestamp, Long toAccountId) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.userId = userId;
        this.transactionTimestamp = transactionTimestamp;
        this.toAccountId = toAccountId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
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

    public OffsetDateTime getTransactionTimestamp() {
        return transactionTimestamp;
    }

    public void setTransactionTimestamp(OffsetDateTime transactionTimestamp) {
        this.transactionTimestamp = transactionTimestamp;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
}
