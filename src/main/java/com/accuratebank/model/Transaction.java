package com.accuratebank.model;

import com.accuratebank.model.enums.TransactionStatus;
import com.accuratebank.model.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Model class representing a financial transaction */
public class Transaction {
  private Integer transactionId;
  private Integer accountId;
  private TransactionType transactionType;
  private BigDecimal amount;
  private BigDecimal balanceAfter;
  private LocalDateTime transactionDate;
  private String description;
  private Integer performedByUserId;
  private TransactionStatus status;
  private Integer relatedAccountId; // For transfers
  private String referenceNumber;
  private String branchCode;

  // Constructors
  public Transaction() {
    this.status = TransactionStatus.COMPLETED;
  }

  public Transaction(
      Integer accountId,
      TransactionType transactionType,
      BigDecimal amount,
      String description,
      Integer performedByUserId,
      String branchCode) {
    this();
    this.accountId = accountId;
    this.transactionType = transactionType;
    this.amount = amount;
    this.description = description;
    this.performedByUserId = performedByUserId;
    this.branchCode = branchCode;
  }

  // Getters and Setters
  public Integer getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(Integer transactionId) {
    this.transactionId = transactionId;
  }

  public Integer getAccountId() {
    return accountId;
  }

  public void setAccountId(Integer accountId) {
    this.accountId = accountId;
  }

  public TransactionType getTransactionType() {
    return transactionType;
  }

  public void setTransactionType(TransactionType transactionType) {
    this.transactionType = transactionType;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public BigDecimal getBalanceAfter() {
    return balanceAfter;
  }

  public void setBalanceAfter(BigDecimal balanceAfter) {
    this.balanceAfter = balanceAfter;
  }

  public LocalDateTime getTransactionDate() {
    return transactionDate;
  }

  public void setTransactionDate(LocalDateTime transactionDate) {
    this.transactionDate = transactionDate;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Integer getPerformedByUserId() {
    return performedByUserId;
  }

  public void setPerformedByUserId(Integer performedByUserId) {
    this.performedByUserId = performedByUserId;
  }

  public TransactionStatus getStatus() {
    return status;
  }

  public void setStatus(TransactionStatus status) {
    this.status = status;
  }

  public Integer getRelatedAccountId() {
    return relatedAccountId;
  }

  public void setRelatedAccountId(Integer relatedAccountId) {
    this.relatedAccountId = relatedAccountId;
  }

  public String getReferenceNumber() {
    return referenceNumber;
  }

  public void setReferenceNumber(String referenceNumber) {
    this.referenceNumber = referenceNumber;
  }

  public String getBranchCode() {
    return branchCode;
  }

  public void setBranchCode(String branchCode) {
    this.branchCode = branchCode;
  }

  @Override
  public String toString() {
    return "Transaction{"
        + "transactionId="
        + transactionId
        + ", accountId="
        + accountId
        + ", transactionType='"
        + transactionType
        + '\''
        + ", amount="
        + amount
        + ", balanceAfter="
        + balanceAfter
        + ", transactionDate="
        + transactionDate
        + ", status='"
        + status
        + '\''
        + ", referenceNumber='"
        + referenceNumber
        + '\''
        + ", branchCode='"
        + branchCode
        + '\''
        + '}';
  }
}
