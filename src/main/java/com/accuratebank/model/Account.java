package com.accuratebank.model;

import com.accuratebank.model.enums.AccountStatus;
import com.accuratebank.model.enums.AccountType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Model class representing a bank account */
public class Account {
  private Integer accountId;
  private String accountNumber;
  private Integer customerId;
  private AccountType accountType;
  private BigDecimal balance;
  private String currency;
  private AccountStatus status;
  private LocalDateTime openedAt;
  private LocalDateTime closedAt;
  private String branchCode;
  private BigDecimal interestRate;

  // Constructors
  public Account() {
    this.balance = BigDecimal.ZERO;
    this.currency = "RWF";
    this.status = AccountStatus.ACTIVE;
  }

  public Account(
      String accountNumber,
      Integer customerId,
      AccountType accountType,
      String branchCode,
      BigDecimal interestRate) {
    this();
    this.accountNumber = accountNumber;
    this.customerId = customerId;
    this.accountType = accountType;
    this.branchCode = branchCode;
    this.interestRate = interestRate;
  }

  // Getters and Setters
  public Integer getAccountId() {
    return accountId;
  }

  public void setAccountId(Integer accountId) {
    this.accountId = accountId;
  }

  public String getAccountNumber() {
    return accountNumber;
  }

  public void setAccountNumber(String accountNumber) {
    this.accountNumber = accountNumber;
  }

  public Integer getCustomerId() {
    return customerId;
  }

  public void setCustomerId(Integer customerId) {
    this.customerId = customerId;
  }

  public AccountType getAccountType() {
    return accountType;
  }

  public void setAccountType(AccountType accountType) {
    this.accountType = accountType;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public void setBalance(BigDecimal balance) {
    this.balance = balance;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public AccountStatus getStatus() {
    return status;
  }

  public void setStatus(AccountStatus status) {
    this.status = status;
  }

  public LocalDateTime getOpenedAt() {
    return openedAt;
  }

  public void setOpenedAt(LocalDateTime openedAt) {
    this.openedAt = openedAt;
  }

  public LocalDateTime getClosedAt() {
    return closedAt;
  }

  public void setClosedAt(LocalDateTime closedAt) {
    this.closedAt = closedAt;
  }

  public String getBranchCode() {
    return branchCode;
  }

  public void setBranchCode(String branchCode) {
    this.branchCode = branchCode;
  }

  public BigDecimal getInterestRate() {
    return interestRate;
  }

  public void setInterestRate(BigDecimal interestRate) {
    this.interestRate = interestRate;
  }

  @Override
  public String toString() {
    return "Account{"
        + "accountId="
        + accountId
        + ", accountNumber='"
        + accountNumber
        + "'"
        + ", customerId="
        + customerId
        + ", accountType="
        + accountType
        + ", balance="
        + balance
        + ", currency='"
        + currency
        + "'"
        + ", status="
        + status
        + ", branchCode='"
        + branchCode
        + "'"
        + '}';
  }
}
