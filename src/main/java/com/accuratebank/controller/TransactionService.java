package com.accuratebank.controller;

import com.accuratebank.dao.*;
import com.accuratebank.model.Account;
import com.accuratebank.model.Transaction;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.AccountStatus;
import com.accuratebank.model.enums.Role;
import com.accuratebank.model.enums.TransactionStatus;
import com.accuratebank.model.enums.TransactionType;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/** Service for handling banking transactions with business rules */
public class TransactionService {

  private final AccountDAO accountDAO;
  private final TransactionDAO transactionDAO;
  private final User currentUser;

  public TransactionService(
      AccountDAO accountDAO, TransactionDAO transactionDAO, User currentUser) {
    // In a real application, dependency injection would be a better approach for
    // DAOs too
    this.accountDAO = accountDAO;
    this.transactionDAO = transactionDAO;
    this.currentUser = currentUser;
  }

  /** Perform a deposit transaction Business Rule: Amount must be positive */
  public boolean deposit(
      Integer accountId, BigDecimal amount, String description, Integer performedByUserId)
      throws SQLException { // Added throws SQLException
    if (!hasPermission(Role.ADMIN, Role.MANAGER, Role.TELLER)) {
      System.err.println("User does not have permission to perform deposits.");
      return false;
    }
    // Validation: Amount must be positive
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      System.err.println("Deposit failed: Amount must be positive");
      return false;
    }

    // Get account
    Optional<Account> accountOpt = accountDAO.findById(accountId);
    if (!accountOpt.isPresent()) {
      System.err.println("Deposit failed: Account not found");
      return false;
    }

    Account account = accountOpt.get();

    // Check if account is active
    if (AccountStatus.ACTIVE != account.getStatus()) {
      System.err.println("Deposit failed: Account is not active");
      return false;
    }

    // Calculate new balance
    BigDecimal newBalance = account.getBalance().add(amount);

    // Update account balance
    accountDAO.updateBalance(accountId, newBalance);

    // Create transaction record
    Transaction transaction = new Transaction();
    transaction.setAccountId(accountId);
    transaction.setTransactionType(TransactionType.DEPOSIT);
    transaction.setAmount(amount);
    transaction.setBalanceAfter(newBalance);
    transaction.setDescription(description);
    transaction.setPerformedByUserId(performedByUserId);
    transaction.setStatus(TransactionStatus.COMPLETED);
    transaction.setReferenceNumber(generateReferenceNumber());
    transaction.setBranchCode(account.getBranchCode());

    transactionDAO.create(transaction);

    return true;
  }

  /**
   * Perform a withdrawal transaction Business Rule: No overdrafts allowed (balance cannot go
   * negative)
   */
  public boolean withdraw(
      Integer accountId, BigDecimal amount, String description, Integer performedByUserId)
      throws SQLException { // Added throws SQLException
    if (!hasPermission(Role.ADMIN, Role.MANAGER, Role.TELLER)) {
      System.err.println("User does not have permission to perform withdrawals.");
      return false;
    }
    // Validation: Amount must be positive
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      System.err.println("Withdrawal failed: Amount must be positive");
      return false;
    }

    // Get account
    Optional<Account> accountOpt = accountDAO.findById(accountId);
    if (!accountOpt.isPresent()) {
      System.err.println("Withdrawal failed: Account not found");
      return false;
    }

    Account account = accountOpt.get();

    // Check if account is active
    if (AccountStatus.ACTIVE != account.getStatus()) {
      System.err.println("Withdrawal failed: Account is not active");
      return false;
    }

    // Business Rule: No overdrafts - check sufficient balance
    if (account.getBalance().compareTo(amount) < 0) {
      System.err.println(
          "Withdrawal failed: Insufficient balance. Available: "
              + account.getBalance()
              + ", Requested: "
              + amount);
      return false;
    }

    // Calculate new balance
    BigDecimal newBalance = account.getBalance().subtract(amount);

    // Update account balance
    accountDAO.updateBalance(accountId, newBalance);

    // Create transaction record
    Transaction transaction = new Transaction();
    transaction.setAccountId(accountId);
    transaction.setTransactionType(TransactionType.WITHDRAWAL);
    transaction.setAmount(amount);
    transaction.setBalanceAfter(newBalance);
    transaction.setDescription(description);
    transaction.setPerformedByUserId(performedByUserId);
    transaction.setStatus(TransactionStatus.COMPLETED);
    transaction.setReferenceNumber(generateReferenceNumber());
    transaction.setBranchCode(account.getBranchCode());

    transactionDAO.create(transaction);

    return true;
  }

  /** Perform a transfer between two accounts Business Rule: No overdrafts on source account */
  public boolean transfer(
      Integer fromAccountId,
      Integer toAccountId,
      BigDecimal amount,
      String description,
      Integer performedByUserId)
      throws SQLException { // Added throws SQLException
    if (!hasPermission(Role.ADMIN, Role.MANAGER, Role.TELLER)) {
      System.err.println("User does not have permission to perform transfers.");
      return false;
    }
    // Validation: Amount must be positive
    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      System.err.println("Transfer failed: Amount must be positive");
      return false;
    }

    // Get both accounts
    Optional<Account> fromAccountOpt = accountDAO.findById(fromAccountId);
    Optional<Account> toAccountOpt = accountDAO.findById(toAccountId);

    if (!fromAccountOpt.isPresent() || !toAccountOpt.isPresent()) {
      System.err.println("Transfer failed: One or both accounts not found");
      return false;
    }

    Account fromAccount = fromAccountOpt.get();
    Account toAccount = toAccountOpt.get();

    // Check if both accounts are active
    if (AccountStatus.ACTIVE != fromAccount.getStatus()
        || AccountStatus.ACTIVE != toAccount.getStatus()) {
      System.err.println("Transfer failed: One or both accounts are not active");
      return false;
    }

    // Business Rule: No overdrafts - check sufficient balance
    if (fromAccount.getBalance().compareTo(amount) < 0) {
      System.err.println("Transfer failed: Insufficient balance in source account");
      return false;
    }

    // Calculate new balances
    BigDecimal newFromBalance = fromAccount.getBalance().subtract(amount);
    BigDecimal newToBalance = toAccount.getBalance().add(amount);

    String referenceNumber = generateReferenceNumber();

    // Update both account balances
    accountDAO.updateBalance(fromAccountId, newFromBalance);
    accountDAO.updateBalance(toAccountId, newToBalance);

    // Create debit transaction for source account
    Transaction debitTxn = new Transaction();
    debitTxn.setAccountId(fromAccountId);
    debitTxn.setTransactionType(TransactionType.TRANSFER);
    debitTxn.setAmount(amount);
    debitTxn.setBalanceAfter(newFromBalance);
    debitTxn.setDescription("Transfer to " + toAccount.getAccountNumber() + ": " + description);
    debitTxn.setPerformedByUserId(performedByUserId);
    debitTxn.setStatus(TransactionStatus.COMPLETED);
    debitTxn.setRelatedAccountId(toAccountId);
    debitTxn.setReferenceNumber(referenceNumber);
    debitTxn.setBranchCode(fromAccount.getBranchCode());

    transactionDAO.create(debitTxn);

    // Create credit transaction for destination account
    Transaction creditTxn = new Transaction();
    creditTxn.setAccountId(toAccountId);
    creditTxn.setTransactionType(TransactionType.TRANSFER);
    creditTxn.setAmount(amount);
    creditTxn.setBalanceAfter(newToBalance);
    creditTxn.setDescription(
        "Transfer from " + fromAccount.getAccountNumber() + ": " + description);
    creditTxn.setPerformedByUserId(performedByUserId);
    creditTxn.setStatus(TransactionStatus.COMPLETED);
    creditTxn.setRelatedAccountId(fromAccount.getAccountId());
    creditTxn.setReferenceNumber(referenceNumber);
    creditTxn.setBranchCode(toAccount.getBranchCode());

    transactionDAO.create(creditTxn);

    return true;
  }

  /** Get transaction history for an account */
  public List<Transaction> getAccountTransactions(Integer accountId)
      throws SQLException { // Added throws SQLException
    if (!hasPermission(Role.ADMIN, Role.MANAGER, Role.TELLER)) {
      System.err.println("User does not have permission to view account transactions.");
      return List.of();
    }
    return transactionDAO.findByAccountId(accountId);
  }

  /** Get recent transactions */
  public List<Transaction> getRecentTransactions(Integer accountId, int limit)
      throws SQLException { // Added throws SQLException
    if (!hasPermission(Role.ADMIN, Role.MANAGER, Role.TELLER)) {
      System.err.println("User does not have permission to view recent transactions.");
      return List.of();
    }
    return transactionDAO.findRecentTransactions(accountId, limit);
  }

  /** Generate a unique reference number for transactions */
  private String generateReferenceNumber() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    return "TXN" + LocalDateTime.now().format(formatter);
  }

  /** Helper method to check if the current user has one of the allowed roles. */
  private boolean hasPermission(Role... allowedRoles) {
    if (currentUser == null || currentUser.getRole() == null) {
      return false;
    }
    for (Role role : allowedRoles) {
      if (currentUser.getRole() == role) {
        return true;
      }
    }
    return false;
  }
}
