package com.accuratebank.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.dao.AccountDAO;
import com.accuratebank.dao.CustomerDAO;
import com.accuratebank.dao.TransactionDAO;
import com.accuratebank.model.Account;
import com.accuratebank.model.Customer;
import com.accuratebank.model.Transaction;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.AccountStatus;
import com.accuratebank.model.enums.AccountType;
import com.accuratebank.model.enums.Role;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AccountServiceTest {

  @Mock private AccountDAO accountDAO;
  @Mock private CustomerDAO customerDAO;
  @Mock private TransactionDAO transactionDAO;

  private AccountService accountService;

  private User currentUserAdmin;
  private User currentUserTeller;
  private User currentUserManager;
  private Account testAccount;
  private Customer testCustomer;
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

    accountService = new AccountService(accountDAO, customerDAO, transactionDAO, currentUserAdmin);

    testTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

    testAccount = new Account();
    testAccount.setAccountId(1);
    testAccount.setAccountNumber("ACC123");
    testAccount.setCustomerId(101);
    testAccount.setAccountType(AccountType.SAVINGS);
    testAccount.setBalance(new BigDecimal("500000.00"));
    testAccount.setCurrency("RWF");
    testAccount.setStatus(AccountStatus.ACTIVE);
    testAccount.setOpenedAt(testTime);
    testAccount.setBranchCode("BR001");
    testAccount.setInterestRate(new BigDecimal("0.05"));

    testCustomer = new Customer();
    testCustomer.setCustomerId(101);
    testCustomer.setFirstName("John");
    testCustomer.setLastName("Doe");
    testCustomer.setBranchCode("BR001");
  }

  // --- createAccount Tests ---
  @Test
  @DisplayName("Admin should create an account successfully")
  void createAccount_admin_success() throws SQLException {
    when(accountDAO.create(any(Account.class))).thenReturn(testAccount);

    Account createdAccount =
        accountService.createAccount(
            101,
            AccountType.CHECKING.name(), // AccountService.createAccount parameter expects String
            new BigDecimal("100.00"),
            "BR001",
            new BigDecimal("0.01"));

    assertNotNull(createdAccount);
    assertEquals("ACC123", createdAccount.getAccountNumber());
    verify(accountDAO, times(1)).create(any(Account.class));
  }

  @Test
  @DisplayName("Teller should not create an account due to permission")
  void createAccount_teller_permissionDenied() throws SQLException {
    accountService =
        new AccountService(
            accountDAO, customerDAO, transactionDAO, currentUserTeller); // Switch to Teller user

    SecurityException thrown =
        assertThrows(
            SecurityException.class,
            () -> {
              accountService.createAccount(
                  101,
                  AccountType.CHECKING
                      .name(), // AccountService.createAccount parameter expects String
                  new BigDecimal("100.00"),
                  "BR001",
                  new BigDecimal("0.01"));
            });
    assertEquals("User does not have permission to create accounts.", thrown.getMessage());
    verify(accountDAO, never()).create(any(Account.class));
  }

  // --- isEligibleForLoan Tests ---
  @Test
  @DisplayName("Should be eligible for loan if balance and amount are within limits")
  void isEligibleForLoan_success() throws SQLException {
    when(accountDAO.getTotalBalanceByCustomer(anyInt())).thenReturn(new BigDecimal("150000.00"));

    boolean eligible =
        accountService.isEligibleForLoan(testCustomer.getCustomerId(), new BigDecimal("300000.00"));

    assertTrue(eligible);
    verify(accountDAO, times(1)).getTotalBalanceByCustomer(testCustomer.getCustomerId());
  }

  @Test
  @DisplayName("Should not be eligible for loan if balance is too low")
  void isEligibleForLoan_minBalanceNotMet() throws SQLException {
    when(accountDAO.getTotalBalanceByCustomer(anyInt()))
        .thenReturn(new BigDecimal("50000.00")); // Below MINIMUM_BALANCE_FOR_LOAN

    boolean eligible =
        accountService.isEligibleForLoan(testCustomer.getCustomerId(), new BigDecimal("300000.00"));

    assertFalse(eligible);
    verify(accountDAO, times(1)).getTotalBalanceByCustomer(testCustomer.getCustomerId());
  }

  @Test
  @DisplayName("Should not be eligible for loan if requested amount exceeds max loan limit")
  void isEligibleForLoan_amountExceedsLimit() throws SQLException {
    when(accountDAO.getTotalBalanceByCustomer(anyInt())).thenReturn(new BigDecimal("150000.00"));

    boolean eligible =
        accountService.isEligibleForLoan(
            testCustomer.getCustomerId(), new BigDecimal("500000.00")); // Exceeds 3x balance

    assertFalse(eligible);
    verify(accountDAO, times(1)).getTotalBalanceByCustomer(testCustomer.getCustomerId());
  }

  // --- createLoanAccount Tests ---
  @Test
  @DisplayName("Should create loan account successfully if eligible")
  void createLoanAccount_success() throws SQLException {
    when(accountDAO.getTotalBalanceByCustomer(anyInt()))
        .thenReturn(new BigDecimal("150000.00")); // Eligible

    // Create a specific loan account to be returned by the mock
    Account loanAccountToBeReturned = new Account();
    loanAccountToBeReturned.setAccountId(testAccount.getAccountId());
    loanAccountToBeReturned.setAccountNumber("LOANACC123");
    loanAccountToBeReturned.setCustomerId(testCustomer.getCustomerId());
    loanAccountToBeReturned.setAccountType(AccountType.LOAN);
    loanAccountToBeReturned.setBalance(new BigDecimal("300000.00"));
    loanAccountToBeReturned.setCurrency("RWF");
    loanAccountToBeReturned.setStatus(AccountStatus.ACTIVE);
    loanAccountToBeReturned.setOpenedAt(testTime);
    loanAccountToBeReturned.setBranchCode("BR001");
    loanAccountToBeReturned.setInterestRate(new BigDecimal("0.08"));

    when(accountDAO.create(any(Account.class))).thenReturn(loanAccountToBeReturned);

    Account createdLoanAccount =
        accountService.createLoanAccount(
            testCustomer.getCustomerId(),
            new BigDecimal("300000.00"),
            "BR001",
            new BigDecimal("0.08"),
            currentUserAdmin.getUserId());

    assertNotNull(createdLoanAccount);
    assertEquals(AccountType.LOAN, createdLoanAccount.getAccountType());
    assertEquals(new BigDecimal("300000.00"), createdLoanAccount.getBalance());
    verify(accountDAO, times(1)).create(any(Account.class));
    verify(transactionDAO, times(1)).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Should not create loan account if not eligible")
  void createLoanAccount_notEligible() throws SQLException {
    when(accountDAO.getTotalBalanceByCustomer(anyInt()))
        .thenReturn(new BigDecimal("50000.00")); // Not eligible

    SQLException thrown =
        assertThrows(
            SQLException.class,
            () -> {
              accountService.createLoanAccount(
                  testCustomer.getCustomerId(),
                  new BigDecimal("100000.00"),
                  "BR001",
                  new BigDecimal("0.08"),
                  currentUserAdmin.getUserId());
            });
    assertEquals("Customer is not eligible for the requested loan amount", thrown.getMessage());
    verify(accountDAO, never()).create(any(Account.class));
    verify(transactionDAO, never()).create(any(Transaction.class));
  }

  // --- makeLoanPayment Tests ---
  @Test
  @DisplayName("Should make loan payment successfully")
  void makeLoanPayment_success() throws SQLException {
    Account loanAccount =
        new Account(
            "LOAN123",
            testCustomer.getCustomerId(),
            AccountType.LOAN,
            "BR001",
            new BigDecimal("0.05"));
    loanAccount.setAccountId(10);
    loanAccount.setBalance(new BigDecimal("100000.00")); // Outstanding loan

    // Use doAnswer to simulate the updateBalance effect on the loanAccount object
    doAnswer(
            invocation -> {
              BigDecimal newBalance = invocation.getArgument(1);
              loanAccount.setBalance(newBalance);
              return null;
            })
        .when(accountDAO)
        .updateBalance(anyInt(), any(BigDecimal.class));

    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(loanAccount));

    boolean success =
        accountService.makeLoanPayment(
            loanAccount.getAccountId(), new BigDecimal("10000.00"), currentUserAdmin.getUserId());

    assertTrue(success);
    // Assert the actual state of the loanAccount object after the service call
    assertEquals(new BigDecimal("90000.00"), loanAccount.getBalance());
    verify(accountDAO, times(1))
        .updateBalance(
            eq(loanAccount.getAccountId()), eq(new BigDecimal("90000.00"))); // Verify exact value
    verify(transactionDAO, times(1)).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Should not make loan payment if account not found")
  void makeLoanPayment_accountNotFound() throws SQLException {
    when(accountDAO.findById(anyInt())).thenReturn(Optional.empty());

    boolean success =
        accountService.makeLoanPayment(999, new BigDecimal("100.00"), currentUserAdmin.getUserId());

    assertFalse(success);
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
    verify(transactionDAO, never()).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Should not make loan payment if account is not a loan account")
  void makeLoanPayment_notLoanAccount() throws SQLException {
    Account savingsAccount =
        new Account(
            "SAV123",
            testCustomer.getCustomerId(),
            AccountType.SAVINGS,
            "BR001",
            new BigDecimal("0.01"));
    savingsAccount.setAccountId(11);

    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(savingsAccount));

    boolean success =
        accountService.makeLoanPayment(
            savingsAccount.getAccountId(), new BigDecimal("100.00"), currentUserAdmin.getUserId());

    assertFalse(success);
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
    verify(transactionDAO, never()).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Should not make loan payment if amount is not positive")
  void makeLoanPayment_amountNotPositive() throws SQLException {
    Account loanAccount =
        new Account(
            "LOAN123",
            testCustomer.getCustomerId(),
            AccountType.LOAN,
            "BR001",
            new BigDecimal("0.05"));
    loanAccount.setAccountId(10);

    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(loanAccount));

    boolean success =
        accountService.makeLoanPayment(
            loanAccount.getAccountId(), BigDecimal.ZERO, currentUserAdmin.getUserId());

    assertFalse(success);
    verify(accountDAO, never()).updateBalance(anyInt(), any(BigDecimal.class));
    verify(transactionDAO, never()).create(any(Transaction.class));
  }

  @Test
  @DisplayName("Should close loan account if fully paid")
  void makeLoanPayment_fullyPaid() throws SQLException {
    Account loanAccount =
        new Account(
            "LOAN123",
            testCustomer.getCustomerId(),
            AccountType.LOAN,
            "BR001",
            new BigDecimal("0.05"));
    loanAccount.setAccountId(10);
    loanAccount.setBalance(new BigDecimal("10000.00")); // Exact amount to pay

    // Use doAnswer to simulate the updateBalance effect on the loanAccount object
    doAnswer(
            invocation -> {
              BigDecimal newBalance = invocation.getArgument(1);
              loanAccount.setBalance(newBalance);
              return null;
            })
        .when(accountDAO)
        .updateBalance(anyInt(), any(BigDecimal.class));

    when(accountDAO.findById(anyInt())).thenReturn(Optional.of(loanAccount));
    // Mock the update method for when the account status is changed to CLOSED
    doNothing().when(accountDAO).update(any(Account.class));

    boolean success =
        accountService.makeLoanPayment(
            loanAccount.getAccountId(), new BigDecimal("10000.00"), currentUserAdmin.getUserId());

    assertTrue(success);
    assertEquals(0, BigDecimal.ZERO.compareTo(loanAccount.getBalance()));
    assertEquals(AccountStatus.CLOSED, loanAccount.getStatus());
    // Use ArgumentCaptor for the BigDecimal argument to compare value ignoring scale
    ArgumentCaptor<BigDecimal> balanceCaptor = ArgumentCaptor.forClass(BigDecimal.class);
    verify(accountDAO, times(1))
        .updateBalance(eq(loanAccount.getAccountId()), balanceCaptor.capture());
    assertEquals(0, balanceCaptor.getValue().compareTo(BigDecimal.ZERO));
    verify(accountDAO, times(1)).update(loanAccount); // Verify update is called to close account
    verify(transactionDAO, times(1)).create(any(Transaction.class));
  }

  // --- getAllAccounts Tests ---
  @Test
  @DisplayName("Should get all accounts successfully")
  void getAllAccounts_success() throws SQLException {
    when(accountDAO.findAll()).thenReturn(List.of(testAccount));

    List<Account> accounts = accountService.getAllAccounts();

    assertFalse(accounts.isEmpty());
    assertEquals(1, accounts.size());
    verify(accountDAO, times(1)).findAll();
  }

  @Test
  @DisplayName("Should handle SQLException when getting all accounts")
  void getAllAccounts_sqlException() throws SQLException {
    when(accountDAO.findAll()).thenThrow(new SQLException("DB Error"));

    List<Account> accounts = accountService.getAllAccounts();

    assertTrue(accounts.isEmpty());
    verify(accountDAO, times(1)).findAll();
  }

  // --- RBAC Tests ---
  @Test
  @DisplayName("Teller should not create loan account due to permission")
  void createLoanAccount_teller_permissionDenied() throws SQLException {
    accountService =
        new AccountService(
            accountDAO, customerDAO, transactionDAO, currentUserTeller); // Switch to Teller user

    SecurityException thrown =
        assertThrows(
            SecurityException.class,
            () -> {
              accountService.createLoanAccount(
                  testCustomer.getCustomerId(),
                  new BigDecimal("100000.00"),
                  "BR001",
                  new BigDecimal("0.08"),
                  currentUserTeller.getUserId());
            });
    assertEquals("User does not have permission to create loan accounts.", thrown.getMessage());
    verify(accountDAO, never()).create(any(Account.class));
    verify(transactionDAO, never()).create(any(Transaction.class));
  }
}
