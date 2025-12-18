package com.accuratebank.controller;

import com.accuratebank.dao.*;
import com.accuratebank.model.Account;
import com.accuratebank.model.Transaction; // Explicitly adding this import at the end of block
import com.accuratebank.model.User;
import com.accuratebank.model.enums.AccountStatus;
import com.accuratebank.model.enums.AccountType;
import com.accuratebank.model.enums.Role;
import com.accuratebank.model.enums.TransactionStatus;
import com.accuratebank.model.enums.TransactionType;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/** Service for account management and loan operations */
public class AccountService {

  private final AccountDAO accountDAO;
  private final CustomerDAO customerDAO;
  private final TransactionDAO transactionDAO;
  private final User currentUser;

  // Loan eligibility constants
  private static final BigDecimal MINIMUM_BALANCE_FOR_LOAN =
      new BigDecimal("100000.00"); // 100,000 RWF
  private static final BigDecimal LOAN_TO_BALANCE_RATIO =
      new BigDecimal("3.0"); // Can borrow up to 3x balance

  public AccountService(
      AccountDAO accountDAO,
      CustomerDAO customerDAO,
      TransactionDAO transactionDAO,
      User currentUser) {
    // In a real application, dependency injection would be a better approach
    this.accountDAO = accountDAO;
    this.customerDAO = customerDAO;
    this.transactionDAO = transactionDAO;
    this.currentUser = currentUser;
  }

  /** Create a new account */
  public Account createAccount(
      Integer customerId,
      String
          accountType, // This parameter is String, but account.setAccountType expects AccountType
      BigDecimal initialDeposit,
      String branchCode,
      BigDecimal interestRate)
      throws SQLException {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      throw new SecurityException("User does not have permission to create accounts.");
    }
    // Generate unique account number
    String accountNumber = generateAccountNumber(branchCode);

    Account account = new Account();
    account.setAccountNumber(accountNumber);
    account.setCustomerId(customerId);
    account.setAccountType(AccountType.valueOf(accountType)); // Convert String to Enum
    account.setBalance(initialDeposit);
    account.setCurrency("RWF");
    account.setStatus(AccountStatus.ACTIVE);
    account.setBranchCode(branchCode);
    account.setInterestRate(interestRate);

    return accountDAO.create(account);
  }

  /** Get all accounts for a customer */
  public List<Account> getCustomerAccounts(Integer customerId) {
    try {
      return accountDAO.findByCustomerId(customerId);
    } catch (SQLException e) {
      System.err.println("Error fetching customer accounts: " + e.getMessage());
      return List.of();
    }
  }

  /** Get account by ID */
  public Optional<Account> getAccountById(Integer accountId) {
    try {
      return accountDAO.findById(accountId);
    } catch (SQLException e) {
      System.err.println("Error fetching account: " + e.getMessage());
      return Optional.empty();
    }
  }

  /** Get account by account number */
  public Optional<Account> getAccountByNumber(String accountNumber) {
    try {
      return accountDAO.findByAccountNumber(accountNumber);
    } catch (SQLException e) {
      System.err.println("Error fetching account: " + e.getMessage());
      return Optional.empty();
    }
  }

  /**
   * Check loan eligibility based on customer's total balance Business Rule: Customer must have
   * minimum balance and loan amount can't exceed 3x total balance
   *
   * @param customerId Customer ID
   * @param loanAmount Requested loan amount
   * @return true if eligible, false otherwise
   */
  public boolean isEligibleForLoan(Integer customerId, BigDecimal loanAmount) {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      throw new SecurityException("User does not have permission to check loan eligibility.");
    }
    try {
      // Get total balance across all active non-loan accounts
      BigDecimal totalBalance = accountDAO.getTotalBalanceByCustomer(customerId);

      // Check minimum balance requirement
      if (totalBalance.compareTo(MINIMUM_BALANCE_FOR_LOAN) < 0) {
        System.out.println(
            "Loan ineligible: Minimum balance requirement not met. "
                + "Required: "
                + MINIMUM_BALANCE_FOR_LOAN
                + ", Available: "
                + totalBalance);
        return false;
      }

      // Calculate maximum loan amount (3x total balance)
      BigDecimal maxLoanAmount = totalBalance.multiply(LOAN_TO_BALANCE_RATIO);

      // Check if requested loan amount is within limit
      if (loanAmount.compareTo(maxLoanAmount) > 0) {
        System.out.println(
            "Loan ineligible: Requested amount exceeds limit. "
                + "Max allowed: "
                + maxLoanAmount
                + ", Requested: "
                + loanAmount);
        return false;
      }

      return true;
    } catch (SQLException e) {
      System.err.println("Error checking loan eligibility: " + e.getMessage());
      return false;
    }
  }

  /**
   * Get maximum loan amount a customer is eligible for
   *
   * @param customerId Customer ID
   * @return Maximum loan amount, or zero if not eligible
   */
  public BigDecimal getMaximumLoanAmount(Integer customerId) {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      System.err.println("User does not have permission to get maximum loan amount.");
      return BigDecimal.ZERO;
    }
    try {
      BigDecimal totalBalance = accountDAO.getTotalBalanceByCustomer(customerId);

      // Check minimum balance requirement
      if (totalBalance.compareTo(MINIMUM_BALANCE_FOR_LOAN) < 0) {
        return BigDecimal.ZERO;
      }

      return totalBalance.multiply(LOAN_TO_BALANCE_RATIO);
    } catch (SQLException e) {
      System.err.println("Error calculating maximum loan: " + e.getMessage());
      return BigDecimal.ZERO;
    }
  }

  /** Create a loan account Business Rule: Must check loan eligibility first */
  public Account createLoanAccount(
      Integer customerId,
      BigDecimal loanAmount,
      String branchCode,
      BigDecimal interestRate,
      Integer performedByUserId)
      throws SQLException {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      throw new SecurityException("User does not have permission to create loan accounts.");
    }
    // Check loan eligibility
    if (!isEligibleForLoan(customerId, loanAmount)) {
      throw new SQLException("Customer is not eligible for the requested loan amount");
    }

    // Generate unique account number
    String accountNumber = generateAccountNumber(branchCode);

    // Create loan account with negative balance (represents debt)
    Account loanAccount = new Account();
    loanAccount.setAccountNumber(accountNumber);
    loanAccount.setCustomerId(customerId);
    loanAccount.setAccountType(AccountType.LOAN);
    loanAccount.setBalance(loanAmount); // Loan accounts store the disbursed amount
    loanAccount.setCurrency("RWF");
    loanAccount.setStatus(AccountStatus.ACTIVE);
    loanAccount.setBranchCode(branchCode);
    loanAccount.setInterestRate(interestRate);

    Account createdAccount = accountDAO.create(loanAccount);

    // Record loan disbursement transaction
    Transaction transaction = new Transaction();
    transaction.setAccountId(createdAccount.getAccountId());
    transaction.setTransactionType(TransactionType.LOAN_DISBURSEMENT);
    transaction.setAmount(loanAmount);
    transaction.setBalanceAfter(loanAmount);
    transaction.setDescription("Loan disbursement");
    transaction.setPerformedByUserId(performedByUserId);
    transaction.setStatus(TransactionStatus.COMPLETED);
    transaction.setReferenceNumber(generateReferenceNumber());
    transaction.setBranchCode(branchCode);

    transactionDAO.create(transaction);

    return createdAccount;
  }

  /** Make a loan payment */
  public boolean makeLoanPayment(
      Integer loanAccountId, BigDecimal paymentAmount, Integer performedByUserId) {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      System.err.println("User does not have permission to make loan payments.");
      return false;
    }
    try {
      Optional<Account> accountOpt = accountDAO.findById(loanAccountId);

      if (!accountOpt.isPresent()) {
        System.err.println("Loan payment failed: Account not found");
        return false;
      }

      Account loanAccount = accountOpt.get();

      if (loanAccount.getAccountType() != AccountType.LOAN) {
        System.err.println("Loan payment failed: Account is not a loan account");
        return false;
      }

      // Validation: Amount must be positive
      if (paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
        System.err.println("Loan payment failed: Amount must be positive");
        return false;
      }

      // Calculate new balance (reducing the loan)
      BigDecimal newBalance = loanAccount.getBalance().subtract(paymentAmount);

      // If overpayment, set to zero
      if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
        newBalance = BigDecimal.ZERO;
      }

      // Update loan account balance
      accountDAO.updateBalance(loanAccountId, newBalance);

      // If loan is fully paid, mark account as closed
      if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
        loanAccount.setStatus(AccountStatus.CLOSED);
        accountDAO.update(loanAccount);
      }

      // Record loan payment transaction
      Transaction transaction = new Transaction();
      transaction.setAccountId(loanAccountId);
      transaction.setTransactionType(TransactionType.LOAN_PAYMENT);
      transaction.setAmount(paymentAmount);
      transaction.setBalanceAfter(newBalance);
      transaction.setDescription("Loan payment");
      transaction.setPerformedByUserId(performedByUserId);
      transaction.setStatus(TransactionStatus.COMPLETED);
      transaction.setReferenceNumber(generateReferenceNumber());
      transaction.setBranchCode(loanAccount.getBranchCode());

      transactionDAO.create(transaction);

      return true;
    } catch (SQLException e) {
      System.err.println("Loan payment error: " + e.getMessage());
      return false;
    }
  }

  /** Generate unique account number */
  private String generateAccountNumber(String branchCode) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    String timestamp = LocalDateTime.now().format(formatter);
    return "ACC" + branchCode + timestamp;
  }

  /** Generate unique reference number */
  private String generateReferenceNumber() {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    return "TXN" + LocalDateTime.now().format(formatter);
  }

  /** Get all accounts */
  public List<Account> getAllAccounts() {
    try {
      return accountDAO.findAll();
    } catch (SQLException e) {
      System.err.println("Error fetching accounts: " + e.getMessage());
      return List.of();
    }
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
