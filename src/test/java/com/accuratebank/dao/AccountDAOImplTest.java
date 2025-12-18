package com.accuratebank.dao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.model.Account;
import com.accuratebank.model.enums.AccountStatus;
import com.accuratebank.model.enums.AccountType;
import com.accuratebank.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AccountDAOImplTest {

  @Mock private static Connection mockConnection;
  @Mock private static PreparedStatement mockPreparedStatement;
  @Mock private static ResultSet mockResultSet;
  @Mock private static Statement mockStatement; // For findAll

  private AccountDAOImpl accountDAO;

  private Account testAccount;
  private LocalDateTime testTime;

  @Mock private DatabaseConnection mockDatabaseConnectionInstance;

  private static MockedStatic<DatabaseConnection> mockedDatabaseConnection;

  @BeforeAll
  static void setUpBeforeAll() {
    mockedDatabaseConnection = mockStatic(DatabaseConnection.class);
  }

  @AfterAll
  static void tearDownAfterAll() {
    mockedDatabaseConnection.close();
  }

  @BeforeEach
  void setUp() throws SQLException {
    accountDAO = new AccountDAOImpl();

    testTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

    when(mockDatabaseConnectionInstance.getConnection()).thenReturn(mockConnection);
    mockedDatabaseConnection
        .when(DatabaseConnection::getInstance)
        .thenReturn(mockDatabaseConnectionInstance);

    testAccount = new Account();
    testAccount.setAccountId(1);
    testAccount.setAccountNumber("ACC001");
    testAccount.setCustomerId(101);
    testAccount.setAccountType(AccountType.SAVINGS); // Use enum directly
    testAccount.setBalance(new BigDecimal("1000.00"));
    testAccount.setCurrency("RWF");
    testAccount.setStatus(AccountStatus.ACTIVE); // Use enum directly
    testAccount.setOpenedAt(testTime);
    testAccount.setBranchCode("BR001");
    testAccount.setInterestRate(new BigDecimal("0.05"));
  }

  @Test
  @DisplayName("Should create a new account successfully")
  void create_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);
    when(mockResultSet.next()).thenReturn(true);
    when(mockResultSet.getInt("account_id")).thenReturn(testAccount.getAccountId());
    when(mockResultSet.getTimestamp("opened_at"))
        .thenReturn(Timestamp.valueOf(testTime.plusHours(1)));
    when(mockResultSet.wasNull()).thenReturn(false);

    Account newAccount =
        new Account("ACC002", 102, AccountType.CHECKING, "BR002", new BigDecimal("0.01"));
    newAccount.setStatus(AccountStatus.ACTIVE);
    Account createdAccount = accountDAO.create(newAccount);

    assertNotNull(createdAccount.getAccountId());
    assertEquals(testAccount.getAccountId(), createdAccount.getAccountId());
    assertEquals(testTime.plusHours(1), createdAccount.getOpenedAt());

    verify(mockPreparedStatement, times(1)).setString(1, newAccount.getAccountNumber());
    verify(mockPreparedStatement, times(1)).setInt(2, newAccount.getCustomerId());
    verify(mockPreparedStatement, times(1)).setString(3, newAccount.getAccountType().name());
    verify(mockPreparedStatement, times(1)).setBigDecimal(4, newAccount.getBalance());
    verify(mockPreparedStatement, times(1)).setString(5, newAccount.getCurrency());
    verify(mockPreparedStatement, times(1)).setString(6, newAccount.getStatus().name());
    verify(mockPreparedStatement, times(1)).setString(7, newAccount.getBranchCode());
    verify(mockPreparedStatement, times(1)).setBigDecimal(8, newAccount.getInterestRate());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find account by ID successfully")
  void findById_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    // Setup for single account
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("account_id")).thenReturn(testAccount.getAccountId());
    when(mockResultSet.getString("account_number")).thenReturn(testAccount.getAccountNumber());
    when(mockResultSet.getInt("customer_id")).thenReturn(testAccount.getCustomerId());
    when(mockResultSet.getString("account_type")).thenReturn(testAccount.getAccountType().name());
    when(mockResultSet.getBigDecimal("balance")).thenReturn(testAccount.getBalance());
    when(mockResultSet.getString("currency")).thenReturn(testAccount.getCurrency());
    when(mockResultSet.getString("status")).thenReturn(testAccount.getStatus().name());
    when(mockResultSet.getTimestamp("opened_at"))
        .thenReturn(Timestamp.valueOf(testAccount.getOpenedAt()));
    when(mockResultSet.getTimestamp("closed_at")).thenReturn(null); // Assuming null for now
    when(mockResultSet.getString("branch_code")).thenReturn(testAccount.getBranchCode());
    when(mockResultSet.getBigDecimal("interest_rate")).thenReturn(testAccount.getInterestRate());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<Account> foundAccount = accountDAO.findById(testAccount.getAccountId());

    assertTrue(foundAccount.isPresent());
    assertEquals(testAccount.getAccountId(), foundAccount.get().getAccountId());
    verify(mockPreparedStatement, times(1)).setInt(1, testAccount.getAccountId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next(); // Only one next() call for Optional retrieval if found
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should return empty optional if account not found by ID")
  void findById_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<Account> foundAccount = accountDAO.findById(999);

    assertFalse(foundAccount.isPresent());
    verify(mockPreparedStatement, times(1)).setInt(1, 999);
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find account by account number successfully")
  void findByAccountNumber_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    // Setup for single account
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("account_id")).thenReturn(testAccount.getAccountId());
    when(mockResultSet.getString("account_number")).thenReturn(testAccount.getAccountNumber());
    when(mockResultSet.getInt("customer_id")).thenReturn(testAccount.getCustomerId());
    when(mockResultSet.getString("account_type")).thenReturn(testAccount.getAccountType().name());
    when(mockResultSet.getBigDecimal("balance")).thenReturn(testAccount.getBalance());
    when(mockResultSet.getString("currency")).thenReturn(testAccount.getCurrency());
    when(mockResultSet.getString("status")).thenReturn(testAccount.getStatus().name());
    when(mockResultSet.getTimestamp("opened_at"))
        .thenReturn(Timestamp.valueOf(testAccount.getOpenedAt()));
    when(mockResultSet.getTimestamp("closed_at")).thenReturn(null); // Assuming null for now
    when(mockResultSet.getString("branch_code")).thenReturn(testAccount.getBranchCode());
    when(mockResultSet.getBigDecimal("interest_rate")).thenReturn(testAccount.getInterestRate());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<Account> foundAccount = accountDAO.findByAccountNumber(testAccount.getAccountNumber());

    assertTrue(foundAccount.isPresent());
    assertEquals(testAccount.getAccountNumber(), foundAccount.get().getAccountNumber());
    verify(mockPreparedStatement, times(1)).setString(1, testAccount.getAccountNumber());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next(); // Only one next() call for Optional retrieval if found
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should return empty optional if account not found by account number")
  void findByAccountNumber_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<Account> foundAccount = accountDAO.findByAccountNumber("NONEXISTENT");

    assertFalse(foundAccount.isPresent());
    verify(mockPreparedStatement, times(1)).setString(1, "NONEXISTENT");
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should update an existing account successfully")
  void update_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);
    testAccount.setBalance(new BigDecimal("1500.00"));
    testAccount.setStatus(AccountStatus.INACTIVE);

    accountDAO.update(testAccount);

    verify(mockPreparedStatement, times(1)).setString(1, testAccount.getAccountNumber());
    verify(mockPreparedStatement, times(1)).setInt(2, testAccount.getCustomerId());
    verify(mockPreparedStatement, times(1)).setString(3, testAccount.getAccountType().name());
    verify(mockPreparedStatement, times(1)).setBigDecimal(4, testAccount.getBalance());
    verify(mockPreparedStatement, times(1)).setString(5, testAccount.getCurrency());
    verify(mockPreparedStatement, times(1)).setString(6, testAccount.getStatus().name());
    verify(mockPreparedStatement, times(1)).setString(7, testAccount.getBranchCode());
    verify(mockPreparedStatement, times(1)).setBigDecimal(8, testAccount.getInterestRate());
    verify(mockPreparedStatement, times(1)).setInt(9, testAccount.getAccountId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should delete an account successfully")
  void delete_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);

    accountDAO.delete(testAccount.getAccountId());

    verify(mockPreparedStatement, times(1)).setInt(1, testAccount.getAccountId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find all accounts successfully")
  void findAll_success() throws SQLException {
    when(mockConnection.createStatement()).thenReturn(mockStatement);
    when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

    Account anotherAccount =
        new Account("ACC003", 103, AccountType.LOAN, "BR003", new BigDecimal("0.10"));
    anotherAccount.setAccountId(2);
    anotherAccount.setOpenedAt(testTime.plusHours(1));
    anotherAccount.setStatus(AccountStatus.ACTIVE);

    // Mock for two accounts - next() will be called three times (true, true, false)
    when(mockResultSet.next()).thenReturn(true, true, false);

    // Stubbing for the first account (testAccount) and then second account
    // (anotherAccount)
    when(mockResultSet.getInt("account_id"))
        .thenReturn(testAccount.getAccountId(), anotherAccount.getAccountId());
    when(mockResultSet.getString("account_number"))
        .thenReturn(testAccount.getAccountNumber(), anotherAccount.getAccountNumber());
    when(mockResultSet.getInt("customer_id"))
        .thenReturn(testAccount.getCustomerId(), anotherAccount.getCustomerId());
    when(mockResultSet.getString("account_type"))
        .thenReturn(testAccount.getAccountType().name(), anotherAccount.getAccountType().name());
    when(mockResultSet.getBigDecimal("balance"))
        .thenReturn(testAccount.getBalance(), anotherAccount.getBalance());
    when(mockResultSet.getString("currency"))
        .thenReturn(testAccount.getCurrency(), anotherAccount.getCurrency());
    when(mockResultSet.getString("status"))
        .thenReturn(testAccount.getStatus().name(), anotherAccount.getStatus().name());
    when(mockResultSet.getTimestamp("opened_at"))
        .thenReturn(
            Timestamp.valueOf(testAccount.getOpenedAt()),
            Timestamp.valueOf(anotherAccount.getOpenedAt()));
    when(mockResultSet.getTimestamp("closed_at")).thenReturn(null, null); // Both not closed
    when(mockResultSet.getString("branch_code"))
        .thenReturn(testAccount.getBranchCode(), anotherAccount.getBranchCode());
    when(mockResultSet.getBigDecimal("interest_rate"))
        .thenReturn(testAccount.getInterestRate(), anotherAccount.getInterestRate());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Account> accounts = accountDAO.findAll();

    assertFalse(accounts.isEmpty());
    assertEquals(2, accounts.size());
    verify(mockStatement, times(1)).executeQuery(anyString());
    verify(mockResultSet, times(3)).next(); // 2 times for data, 1 time for false
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find accounts by customer ID successfully")
  void findByCustomerId_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    // Setup for single account
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("account_id")).thenReturn(testAccount.getAccountId());
    when(mockResultSet.getString("account_number")).thenReturn(testAccount.getAccountNumber());
    when(mockResultSet.getInt("customer_id")).thenReturn(testAccount.getCustomerId());
    when(mockResultSet.getString("account_type")).thenReturn(testAccount.getAccountType().name());
    when(mockResultSet.getBigDecimal("balance")).thenReturn(testAccount.getBalance());
    when(mockResultSet.getString("currency")).thenReturn(testAccount.getCurrency());
    when(mockResultSet.getString("status")).thenReturn(testAccount.getStatus().name());
    when(mockResultSet.getTimestamp("opened_at"))
        .thenReturn(Timestamp.valueOf(testAccount.getOpenedAt()));
    when(mockResultSet.getTimestamp("closed_at")).thenReturn(null); // Assuming null for now
    when(mockResultSet.getString("branch_code")).thenReturn(testAccount.getBranchCode());
    when(mockResultSet.getBigDecimal("interest_rate")).thenReturn(testAccount.getInterestRate());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Account> accounts = accountDAO.findByCustomerId(testAccount.getCustomerId());

    assertFalse(accounts.isEmpty());
    assertEquals(1, accounts.size());
    assertEquals(testAccount.getCustomerId(), accounts.get(0).getCustomerId());
    verify(mockPreparedStatement, times(1)).setInt(1, testAccount.getCustomerId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(2)).next(); // 2 times for data, 1 time for false
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find accounts by branch successfully")
  void findByBranch_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    // Setup for single account
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("account_id")).thenReturn(testAccount.getAccountId());
    when(mockResultSet.getString("account_number")).thenReturn(testAccount.getAccountNumber());
    when(mockResultSet.getInt("customer_id")).thenReturn(testAccount.getCustomerId());
    when(mockResultSet.getString("account_type")).thenReturn(testAccount.getAccountType().name());
    when(mockResultSet.getBigDecimal("balance")).thenReturn(testAccount.getBalance());
    when(mockResultSet.getString("currency")).thenReturn(testAccount.getCurrency());
    when(mockResultSet.getString("status")).thenReturn(testAccount.getStatus().name());
    when(mockResultSet.getTimestamp("opened_at"))
        .thenReturn(Timestamp.valueOf(testAccount.getOpenedAt()));
    when(mockResultSet.getTimestamp("closed_at")).thenReturn(null); // Assuming null for now
    when(mockResultSet.getString("branch_code")).thenReturn(testAccount.getBranchCode());
    when(mockResultSet.getBigDecimal("interest_rate")).thenReturn(testAccount.getInterestRate());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Account> accounts = accountDAO.findByBranch(testAccount.getBranchCode());

    assertFalse(accounts.isEmpty());
    assertEquals(1, accounts.size());
    assertEquals(testAccount.getBranchCode(), accounts.get(0).getBranchCode());
    verify(mockPreparedStatement, times(1)).setString(1, testAccount.getBranchCode());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(2)).next(); // 2 times for data, 1 time for false
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should update account balance successfully")
  void updateBalance_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);
    BigDecimal newBalance = new BigDecimal("2000.00");

    accountDAO.updateBalance(testAccount.getAccountId(), newBalance);

    verify(mockPreparedStatement, times(1)).setBigDecimal(1, newBalance);
    verify(mockPreparedStatement, times(1)).setInt(2, testAccount.getAccountId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should get total balance by customer successfully")
  void getTotalBalanceByCustomer_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true);
    when(mockResultSet.getBigDecimal("total")).thenReturn(new BigDecimal("5000.00"));

    BigDecimal totalBalance = accountDAO.getTotalBalanceByCustomer(testAccount.getCustomerId());

    assertNotNull(totalBalance);
    assertEquals(new BigDecimal("5000.00"), totalBalance);
    verify(mockPreparedStatement, times(1)).setInt(1, testAccount.getCustomerId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should get zero total balance if no active non-loan accounts")
  void getTotalBalanceByCustomer_zeroBalance() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true);
    when(mockResultSet.getBigDecimal("total")).thenReturn(BigDecimal.ZERO);

    BigDecimal totalBalance = accountDAO.getTotalBalanceByCustomer(testAccount.getCustomerId());

    assertNotNull(totalBalance);
    assertEquals(BigDecimal.ZERO, totalBalance);
    verify(mockPreparedStatement, times(1)).setInt(1, testAccount.getCustomerId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }
}
