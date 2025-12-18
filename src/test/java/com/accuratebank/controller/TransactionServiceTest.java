package com.accuratebank.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.dao.AccountDAO;
import com.accuratebank.dao.TransactionDAO;
import com.accuratebank.model.Account;
import com.accuratebank.model.Transaction;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.AccountStatus;
import com.accuratebank.model.enums.AccountType;
import com.accuratebank.model.enums.Role;
import com.accuratebank.model.enums.TransactionType;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TransactionServiceTest {

  @Mock private AccountDAO accountDAO;
  @Mock private TransactionDAO transactionDAO;

  private TransactionService transactionService;

  private User currentUserAdmin;
  private User currentUserTeller;
  private User currentUserManager;
  private User currentUserCustomer; // Added
  private Account testAccount;
  private LocalDateTime testTime;

  @BeforeEach
  void setUp() {
    currentUserAdmin =
        new User("admin", "pass", Role.ADMIN, "Admin User", "admin@bank.com", "BR001");
    currentUserAdmin.setUserId(1);
    currentUserAdmin.setCreatedAt(LocalDateTime.now());
    currentUserAdmin.setLastLogin(LocalDateTime.now());
    currentUserAdmin.setActive(true);

    currentUserTeller =
        new User("teller", "pass", Role.TELLER, "Teller User", "teller@bank.com", "BR001");
    currentUserTeller.setUserId(2);
    currentUserTeller.setCreatedAt(LocalDateTime.now());
    currentUserTeller.setLastLogin(LocalDateTime.now());
    currentUserTeller.setActive(true);

    currentUserManager =
        new User("manager", "pass", Role.MANAGER, "Manager User", "manager@bank.com", "BR001");
    currentUserManager.setUserId(3);
    currentUserManager.setCreatedAt(LocalDateTime.now());
    currentUserManager.setLastLogin(LocalDateTime.now());
    currentUserManager.setActive(true);

    currentUserCustomer =
        new User("customer", "pass", Role.CUSTOMER, "Customer User", "customer@bank.com", "BR001");
    currentUserCustomer.setUserId(4);
    currentUserCustomer.setCreatedAt(LocalDateTime.now());
    currentUserCustomer.setLastLogin(LocalDateTime.now());
    currentUserCustomer.setActive(true);

    transactionService = new TransactionService(accountDAO, transactionDAO, currentUserAdmin);

    testTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

    testAccount = new Account();
    testAccount.setAccountId(1);
    testAccount.setAccountNumber("ACC123");
    testAccount.setCustomerId(101);
    testAccount.setAccountType(AccountType.SAVINGS);
    testAccount.setBalance(new BigDecimal("1000.00"));
    testAccount.setCurrency("RWF");
    testAccount.setStatus(AccountStatus.ACTIVE);
    testAccount.setOpenedAt(testTime);
    testAccount.setBranchCode("BR001");
    testAccount.setInterestRate(new BigDecimal("0.05"));
  }

  // --- Deposit Tests ---
  @Test
  @DisplayName("Admin should deposit successfully")
  void deposit_admin_success() throws SQLException { // Added throws SQLException
    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(testAccount));
    // Simulate balance update
    doAnswer(
            invocation -> {
              BigDecimal newBalance = invocation.getArgument(1);
              testAccount.setBalance(newBalance);
              return null;
            })
        .when(accountDAO)
        .updateBalance(anyInt(), any(BigDecimal.class));

    // Mock Transaction creation to return a valid transaction with ID and date
    Transaction createdTxn = new Transaction();
    createdTxn.setTransactionId(10);
    createdTxn.setTransactionDate(LocalDateTime.now());
    doReturn(createdTxn).when(transactionDAO).create(any(Transaction.class));

    boolean result =
        transactionService.deposit(
            testAccount.getAccountId(),
            new BigDecimal("500.00"),
            "Cash Deposit",
            currentUserAdmin.getUserId());

    assertTrue(result);
    assertEquals(new BigDecimal("1500.00"), testAccount.getBalance());
    verify(accountDAO, times(1)).findById(testAccount.getAccountId());
    verify(accountDAO, times(1))
        .updateBalance(eq(testAccount.getAccountId()), eq(new BigDecimal("1500.00")));
    verify(transactionDAO, times(1)).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Customer should not deposit due to permission") // Changed from Teller
  void deposit_customer_permissionDenied() throws SQLException { // Changed from Teller
    transactionService =
        new TransactionService(
            accountDAO, transactionDAO, currentUserCustomer); // Switch to Customer user

    boolean result =
        transactionService.deposit(
            testAccount.getAccountId(),
            new BigDecimal("500.00"),
            "Cash Deposit",
            currentUserCustomer.getUserId());

    assertFalse(result);
    verify(accountDAO, never()).findById(anyInt());
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
    verify(transactionDAO, never()).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Deposit should fail if amount is not positive")
  void deposit_negativeAmount() throws SQLException {
    boolean result =
        transactionService.deposit(
            testAccount.getAccountId(),
            new BigDecimal("-100.00"),
            "Invalid Deposit",
            currentUserAdmin.getUserId());

    assertFalse(result);
    verify(accountDAO, never()).findById(anyInt());
  }

  @Test
  @DisplayName("Deposit should fail if account not found")
  void deposit_accountNotFound() throws SQLException {
    when(accountDAO.findById(anyInt())).thenReturn(Optional.empty());

    boolean result =
        transactionService.deposit(
            testAccount.getAccountId(),
            new BigDecimal("100.00"),
            "Deposit",
            currentUserAdmin.getUserId());

    assertFalse(result);
    verify(accountDAO, times(1)).findById(testAccount.getAccountId());
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
  }

  @Test
  @DisplayName("Deposit should fail if account is not active")
  void deposit_inactiveAccount() throws SQLException {
    testAccount.setStatus(AccountStatus.INACTIVE);
    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(testAccount));

    boolean result =
        transactionService.deposit(
            testAccount.getAccountId(),
            new BigDecimal("100.00"),
            "Deposit",
            currentUserAdmin.getUserId());

    assertFalse(result);
    verify(accountDAO, times(1)).findById(testAccount.getAccountId());
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
  }

  // --- Withdrawal Tests ---
  @Test
  @DisplayName("Admin should withdraw successfully")
  void withdraw_admin_success() throws SQLException { // Added throws SQLException
    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(testAccount));
    // Simulate balance update
    doAnswer(
            invocation -> {
              BigDecimal newBalance = invocation.getArgument(1);
              testAccount.setBalance(newBalance);
              return null;
            })
        .when(accountDAO)
        .updateBalance(anyInt(), any(BigDecimal.class));

    // Mock Transaction creation to return a valid transaction with ID and date
    Transaction createdTxn = new Transaction();
    createdTxn.setTransactionId(11);
    createdTxn.setTransactionDate(LocalDateTime.now());
    doReturn(createdTxn).when(transactionDAO).create(any(Transaction.class));

    boolean result =
        transactionService.withdraw(
            testAccount.getAccountId(),
            new BigDecimal("200.00"),
            "Cash Withdrawal",
            currentUserAdmin.getUserId());

    assertTrue(result);
    assertEquals(new BigDecimal("800.00"), testAccount.getBalance());
    verify(accountDAO, times(1)).findById(testAccount.getAccountId());
    verify(accountDAO, times(1))
        .updateBalance(eq(testAccount.getAccountId()), eq(new BigDecimal("800.00")));
    verify(transactionDAO, times(1)).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Withdrawal should fail if insufficient balance")
  void withdraw_insufficientBalance() throws SQLException {
    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(testAccount));

    boolean result =
        transactionService.withdraw(
            testAccount.getAccountId(),
            new BigDecimal("2000.00"),
            "Withdrawal",
            currentUserAdmin.getUserId());

    assertFalse(result);
    verify(accountDAO, times(1)).findById(testAccount.getAccountId());
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
  }

  // --- Transfer Tests ---
  @Test
  @DisplayName("Admin should transfer successfully")
  void transfer_admin_success() throws SQLException { // Added throws SQLException
    Account fromAccount =
        new Account("FROM123", 101, AccountType.CHECKING, "BR001", BigDecimal.ZERO);
    fromAccount.setAccountId(1);
    fromAccount.setBalance(new BigDecimal("1000.00"));
    fromAccount.setStatus(AccountStatus.ACTIVE);

    Account toAccount = new Account("TO456", 102, AccountType.SAVINGS, "BR001", BigDecimal.ZERO);
    toAccount.setAccountId(2);
    toAccount.setBalance(new BigDecimal("500.00"));
    toAccount.setStatus(AccountStatus.ACTIVE);

    when(accountDAO.findById(eq(fromAccount.getAccountId()))).thenReturn(Optional.of(fromAccount));
    when(accountDAO.findById(eq(toAccount.getAccountId()))).thenReturn(Optional.of(toAccount));

    // Simulate balance updates for both accounts
    doAnswer(
            invocation -> {
              Integer accountId = invocation.getArgument(0);
              BigDecimal newBalance = invocation.getArgument(1);
              if (accountId.equals(fromAccount.getAccountId())) {
                fromAccount.setBalance(newBalance);
              } else if (accountId.equals(toAccount.getAccountId())) {
                toAccount.setBalance(newBalance);
              }
              return null;
            })
        .when(accountDAO)
        .updateBalance(anyInt(), any(BigDecimal.class));

    // Mock Transaction creation to return a valid transaction with ID and date
    Transaction createdTxn1 = new Transaction();
    createdTxn1.setTransactionId(12);
    createdTxn1.setTransactionDate(LocalDateTime.now());
    Transaction createdTxn2 = new Transaction();
    createdTxn2.setTransactionId(13);
    createdTxn2.setTransactionDate(LocalDateTime.now());
    doReturn(createdTxn1)
        .doReturn(createdTxn2) // Chain return values for multiple calls to create
        .when(transactionDAO)
        .create(any(Transaction.class));

    boolean result =
        transactionService.transfer(
            fromAccount.getAccountId(),
            toAccount.getAccountId(),
            new BigDecimal("200.00"),
            "Test Transfer",
            currentUserAdmin.getUserId());

    assertTrue(result);
    assertEquals(new BigDecimal("800.00"), fromAccount.getBalance());
    assertEquals(new BigDecimal("700.00"), toAccount.getBalance());

    verify(accountDAO, times(1))
        .updateBalance(eq(fromAccount.getAccountId()), eq(new BigDecimal("800.00")));
    verify(accountDAO, times(1))
        .updateBalance(eq(toAccount.getAccountId()), eq(new BigDecimal("700.00")));
    verify(transactionDAO, times(2)).create(any(Transaction.class)); // Two transactions created
  }

  @Test
  @DisplayName("Transfer should fail if insufficient balance in fromAccount")
  void transfer_insufficientBalance() throws SQLException {
    Account fromAccount =
        new Account("FROM123", 101, AccountType.CHECKING, "BR001", BigDecimal.ZERO);
    fromAccount.setAccountId(1);
    fromAccount.setBalance(new BigDecimal("100.00"));
    fromAccount.setStatus(AccountStatus.ACTIVE);

    Account toAccount = new Account("TO456", 102, AccountType.SAVINGS, "BR001", BigDecimal.ZERO);
    toAccount.setAccountId(2);
    toAccount.setBalance(new BigDecimal("500.00"));
    toAccount.setStatus(AccountStatus.ACTIVE);

    when(accountDAO.findById(eq(fromAccount.getAccountId()))).thenReturn(Optional.of(fromAccount));
    when(accountDAO.findById(eq(toAccount.getAccountId()))).thenReturn(Optional.of(toAccount));

    boolean result =
        transactionService.transfer(
            fromAccount.getAccountId(),
            toAccount.getAccountId(),
            new BigDecimal("200.00"),
            "Test Transfer",
            currentUserAdmin.getUserId());

    assertFalse(result);
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
    verify(transactionDAO, never()).create(any(Transaction.class));
  }

  // --- getAccountTransactions Tests ---
  @Test
  @DisplayName("Admin should get account transactions successfully")
  void getAccountTransactions_admin_success() throws SQLException {
    Transaction txn1 = new Transaction();
    txn1.setTransactionId(1);
    txn1.setAccountId(testAccount.getAccountId());
    txn1.setAmount(new BigDecimal("100.00"));
    txn1.setTransactionType(TransactionType.DEPOSIT);

    when(transactionDAO.findByAccountId(anyInt())).thenReturn(List.of(txn1));

    List<Transaction> transactions =
        transactionService.getAccountTransactions(testAccount.getAccountId());

    assertFalse(transactions.isEmpty());
    assertEquals(1, transactions.size());
    verify(transactionDAO, times(1)).findByAccountId(testAccount.getAccountId());
  }

  @Test
  @DisplayName(
      "Customer should not get account transactions due to permission") // Changed from Teller
  void getAccountTransactions_customer_permissionDenied()
      throws SQLException { // Changed from Teller
    transactionService =
        new TransactionService(
            accountDAO, transactionDAO, currentUserCustomer); // Switch to Customer user

    List<Transaction> transactions =
        transactionService.getAccountTransactions(testAccount.getAccountId());

    assertTrue(transactions.isEmpty());
    verify(transactionDAO, never()).findByAccountId(anyInt());
  }

  // --- getRecentTransactions Tests ---
  @Test
  @DisplayName("Admin should get recent transactions successfully")
  void getRecentTransactions_admin_success() throws SQLException {
    Transaction txn1 = new Transaction();
    txn1.setTransactionId(1);
    txn1.setAccountId(testAccount.getAccountId());
    txn1.setAmount(new BigDecimal("100.00"));
    txn1.setTransactionType(TransactionType.DEPOSIT);

    when(transactionDAO.findRecentTransactions(anyInt(), anyInt())).thenReturn(List.of(txn1));

    List<Transaction> transactions =
        transactionService.getRecentTransactions(testAccount.getAccountId(), 5);

    assertFalse(transactions.isEmpty());
    assertEquals(1, transactions.size());
    verify(transactionDAO, times(1)).findRecentTransactions(testAccount.getAccountId(), 5);
  }

  @Test
  @DisplayName(
      "Customer should not get recent transactions due to permission") // Changed from Teller
  void getRecentTransactions_customer_permissionDenied()
      throws SQLException { // Changed from Teller
    transactionService =
        new TransactionService(
            accountDAO, transactionDAO, currentUserCustomer); // Switch to Customer user

    List<Transaction> transactions =
        transactionService.getRecentTransactions(testAccount.getAccountId(), 5);

    assertTrue(transactions.isEmpty());
    verify(transactionDAO, never()).findRecentTransactions(anyInt(), anyInt());
  }
}
