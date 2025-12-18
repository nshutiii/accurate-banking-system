package com.accuratebank.dao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.model.Transaction;
import com.accuratebank.model.enums.TransactionStatus;
import com.accuratebank.model.enums.TransactionType;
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
class TransactionDAOImplTest {

  @Mock private static Connection mockConnection;
  @Mock private static PreparedStatement mockPreparedStatement;
  @Mock private static ResultSet mockResultSet;
  @Mock private static Statement mockStatement; // For findAll

  private TransactionDAOImpl transactionDAO;

  private Transaction testTransaction;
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
    transactionDAO = new TransactionDAOImpl();

    testTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

    when(mockDatabaseConnectionInstance.getConnection()).thenReturn(mockConnection);
    mockedDatabaseConnection
        .when(DatabaseConnection::getInstance)
        .thenReturn(mockDatabaseConnectionInstance);

    testTransaction = new Transaction();
    testTransaction.setTransactionId(1);
    testTransaction.setAccountId(101);
    testTransaction.setTransactionType(TransactionType.DEPOSIT);
    testTransaction.setAmount(new BigDecimal("500.00"));
    testTransaction.setBalanceAfter(new BigDecimal("1500.00"));
    testTransaction.setTransactionDate(testTime);
    testTransaction.setDescription("Test Deposit");
    testTransaction.setPerformedByUserId(1);
    testTransaction.setStatus(TransactionStatus.COMPLETED);
    testTransaction.setRelatedAccountId(null);
    testTransaction.setReferenceNumber("REF123");
    testTransaction.setBranchCode("BR001");
  }

  @Test
  @DisplayName("Should create a new transaction successfully")
  void create_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1); // For statement.executeUpdate()

    // Mock for RETURNING clause
    when(mockResultSet.next()).thenReturn(true);
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTime.plusHours(1)));
    when(mockResultSet.wasNull()).thenReturn(false);

    Transaction newTransaction =
        new Transaction(
            102,
            TransactionType.WITHDRAWAL,
            new BigDecimal("100.00"),
            "Test Withdrawal",
            2,
            "BR002");
    Transaction createdTransaction = transactionDAO.create(newTransaction);

    assertNotNull(createdTransaction.getTransactionId());
    assertEquals(testTransaction.getTransactionId(), createdTransaction.getTransactionId());
    assertEquals(testTime.plusHours(1), createdTransaction.getTransactionDate());

    verify(mockPreparedStatement, times(1)).setInt(1, newTransaction.getAccountId());
    verify(mockPreparedStatement, times(1))
        .setString(2, newTransaction.getTransactionType().name());
    verify(mockPreparedStatement, times(1)).setBigDecimal(3, newTransaction.getAmount());
    verify(mockPreparedStatement, times(1)).setBigDecimal(4, newTransaction.getBalanceAfter());
    verify(mockPreparedStatement, times(1)).setString(5, newTransaction.getDescription());
    verify(mockPreparedStatement, times(1)).setInt(6, newTransaction.getPerformedByUserId());
    verify(mockPreparedStatement, times(1)).setString(7, newTransaction.getStatus().name());
    verify(mockPreparedStatement, times(1)).setNull(8, Types.INTEGER); // related_account_id is null
    verify(mockPreparedStatement, times(1)).setString(9, newTransaction.getReferenceNumber());
    verify(mockPreparedStatement, times(1)).setString(10, newTransaction.getBranchCode());
    verify(mockPreparedStatement, times(1)).executeQuery(); // executeQuery for RETURNING
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find transaction by ID successfully")
  void findById_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id")).thenReturn(testTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount")).thenReturn(testTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTransaction.getTransactionDate()));
    when(mockResultSet.getString("description")).thenReturn(testTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status")).thenReturn(testTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id"))
        .thenReturn(0); // Assuming null or 0 if not present
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code")).thenReturn(testTransaction.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<Transaction> foundTransaction =
        transactionDAO.findById(testTransaction.getTransactionId());

    assertTrue(foundTransaction.isPresent());
    assertEquals(testTransaction.getTransactionId(), foundTransaction.get().getTransactionId());
    verify(mockPreparedStatement, times(1)).setInt(1, testTransaction.getTransactionId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should return empty optional if transaction not found by ID")
  void findById_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<Transaction> foundTransaction = transactionDAO.findById(999);

    assertFalse(foundTransaction.isPresent());
    verify(mockPreparedStatement, times(1)).setInt(1, 999);
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find transaction by reference number successfully")
  void findByReferenceNumber_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id")).thenReturn(testTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount")).thenReturn(testTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTransaction.getTransactionDate()));
    when(mockResultSet.getString("description")).thenReturn(testTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status")).thenReturn(testTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id"))
        .thenReturn(0); // Assuming null or 0 if not present
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code")).thenReturn(testTransaction.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<Transaction> foundTransaction =
        transactionDAO.findByReferenceNumber(testTransaction.getReferenceNumber());

    assertTrue(foundTransaction.isPresent());
    assertEquals(testTransaction.getReferenceNumber(), foundTransaction.get().getReferenceNumber());
    verify(mockPreparedStatement, times(1)).setString(1, testTransaction.getReferenceNumber());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should return empty optional if transaction not found by reference number")
  void findByReferenceNumber_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<Transaction> foundTransaction = transactionDAO.findByReferenceNumber("NONEXISTENT");

    assertFalse(foundTransaction.isPresent());
    verify(mockPreparedStatement, times(1)).setString(1, "NONEXISTENT");
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find transactions by account ID successfully")
  void findByAccountId_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

    Transaction anotherTransaction =
        new Transaction(
            101,
            TransactionType.TRANSFER,
            new BigDecimal("100.00"),
            "Transfer Out",
            testTransaction.getPerformedByUserId(),
            testTransaction.getBranchCode());
    anotherTransaction.setTransactionId(2);
    anotherTransaction.setTransactionDate(testTime.plusHours(1));
    anotherTransaction.setBalanceAfter(new BigDecimal("1400.00"));
    anotherTransaction.setStatus(TransactionStatus.COMPLETED);
    anotherTransaction.setReferenceNumber("REF456");

    // Mock for two transactions - next() will be called three times (true, true,
    // false)
    when(mockResultSet.next()).thenReturn(true, true, false);

    // Stubbing for the first transaction (testTransaction)
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id")).thenReturn(testTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount")).thenReturn(testTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTransaction.getTransactionDate()));
    when(mockResultSet.getString("description")).thenReturn(testTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status")).thenReturn(testTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id")).thenReturn(0);
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code")).thenReturn(testTransaction.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    // Stubbing for the second transaction (anotherTransaction)
    when(mockResultSet.getInt("transaction_id"))
        .thenReturn(testTransaction.getTransactionId())
        .thenReturn(anotherTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id"))
        .thenReturn(testTransaction.getAccountId())
        .thenReturn(anotherTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name())
        .thenReturn(anotherTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount"))
        .thenReturn(testTransaction.getAmount())
        .thenReturn(anotherTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter())
        .thenReturn(anotherTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(
            Timestamp.valueOf(testTransaction.getTransactionDate()),
            Timestamp.valueOf(anotherTransaction.getTransactionDate()));
    when(mockResultSet.getString("description"))
        .thenReturn(testTransaction.getDescription())
        .thenReturn(anotherTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId())
        .thenReturn(anotherTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status"))
        .thenReturn(testTransaction.getStatus().name())
        .thenReturn(anotherTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id"))
        .thenReturn(
            0,
            anotherTransaction.getRelatedAccountId() != null
                ? anotherTransaction.getRelatedAccountId()
                : 0);
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber())
        .thenReturn(anotherTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code"))
        .thenReturn(testTransaction.getBranchCode())
        .thenReturn(anotherTransaction.getBranchCode());

    List<Transaction> transactions = transactionDAO.findByAccountId(testTransaction.getAccountId());

    assertFalse(transactions.isEmpty());
    assertEquals(2, transactions.size());
    verify(mockPreparedStatement, times(1)).setInt(1, testTransaction.getAccountId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(3)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find transactions by account ID and date range successfully")
  void findByAccountIdAndDateRange_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

    when(mockResultSet.next()).thenReturn(true).thenReturn(false); // Single transaction
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id")).thenReturn(testTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount")).thenReturn(testTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTransaction.getTransactionDate()));
    when(mockResultSet.getString("description")).thenReturn(testTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status")).thenReturn(testTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id")).thenReturn(0);
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code")).thenReturn(testTransaction.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    LocalDateTime startDate = testTime.minusDays(1);
    LocalDateTime endDate = testTime.plusDays(1);

    List<Transaction> transactions =
        transactionDAO.findByAccountIdAndDateRange(
            testTransaction.getAccountId(), startDate, endDate);

    assertFalse(transactions.isEmpty());
    assertEquals(1, transactions.size());
    verify(mockPreparedStatement, times(1)).setInt(1, testTransaction.getAccountId());
    verify(mockPreparedStatement, times(1)).setTimestamp(2, Timestamp.valueOf(startDate));
    verify(mockPreparedStatement, times(1)).setTimestamp(3, Timestamp.valueOf(endDate));
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(2)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find transactions by branch successfully")
  void findByBranch_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true).thenReturn(false); // Single transaction
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id")).thenReturn(testTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount")).thenReturn(testTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTransaction.getTransactionDate()));
    when(mockResultSet.getString("description")).thenReturn(testTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status")).thenReturn(testTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id")).thenReturn(0);
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code")).thenReturn(testTransaction.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Transaction> transactions = transactionDAO.findByBranch(testTransaction.getBranchCode());

    assertFalse(transactions.isEmpty());
    assertEquals(1, transactions.size());
    assertEquals(testTransaction.getBranchCode(), transactions.get(0).getBranchCode());
    verify(mockPreparedStatement, times(1)).setString(1, testTransaction.getBranchCode());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(2)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find all transactions successfully")
  void findAll_success() throws SQLException {
    when(mockConnection.createStatement()).thenReturn(mockStatement);
    when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

    Transaction anotherTransaction =
        new Transaction(
            102,
            TransactionType.DEPOSIT,
            new BigDecimal("200.00"),
            "Another Deposit",
            testTransaction.getPerformedByUserId(),
            testTransaction.getBranchCode());
    anotherTransaction.setTransactionId(2);
    anotherTransaction.setTransactionDate(testTime.plusHours(1));
    anotherTransaction.setBalanceAfter(new BigDecimal("1700.00"));
    anotherTransaction.setStatus(TransactionStatus.COMPLETED);
    anotherTransaction.setReferenceNumber("REF789");

    // Mock for two transactions - next() will be called three times (true, true,
    // false)
    when(mockResultSet.next()).thenReturn(true, true, false);

    // Stubbing for the first transaction (testTransaction)
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id")).thenReturn(testTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount")).thenReturn(testTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTransaction.getTransactionDate()));
    when(mockResultSet.getString("description")).thenReturn(testTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status")).thenReturn(testTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id")).thenReturn(0);
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code")).thenReturn(testTransaction.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    // Stubbing for the second transaction (anotherTransaction) - subsequent calls
    when(mockResultSet.getInt("transaction_id"))
        .thenReturn(testTransaction.getTransactionId())
        .thenReturn(anotherTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id"))
        .thenReturn(testTransaction.getAccountId())
        .thenReturn(anotherTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name())
        .thenReturn(anotherTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount"))
        .thenReturn(testTransaction.getAmount())
        .thenReturn(anotherTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter())
        .thenReturn(anotherTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(
            Timestamp.valueOf(testTransaction.getTransactionDate()),
            Timestamp.valueOf(anotherTransaction.getTransactionDate()));
    when(mockResultSet.getString("description"))
        .thenReturn(testTransaction.getDescription())
        .thenReturn(anotherTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId())
        .thenReturn(anotherTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status"))
        .thenReturn(testTransaction.getStatus().name())
        .thenReturn(anotherTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id"))
        .thenReturn(
            0,
            anotherTransaction.getRelatedAccountId() != null
                ? anotherTransaction.getRelatedAccountId()
                : 0);
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber())
        .thenReturn(anotherTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code"))
        .thenReturn(testTransaction.getBranchCode())
        .thenReturn(anotherTransaction.getBranchCode());

    List<Transaction> transactions = transactionDAO.findAll();

    assertFalse(transactions.isEmpty());
    assertEquals(2, transactions.size());
    verify(mockStatement, times(1)).executeQuery(anyString());
    verify(mockResultSet, times(3)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find recent transactions successfully")
  void findRecentTransactions_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

    when(mockResultSet.next()).thenReturn(true).thenReturn(false); // Single transaction
    when(mockResultSet.getInt("transaction_id")).thenReturn(testTransaction.getTransactionId());
    when(mockResultSet.getInt("account_id")).thenReturn(testTransaction.getAccountId());
    when(mockResultSet.getString("transaction_type"))
        .thenReturn(testTransaction.getTransactionType().name());
    when(mockResultSet.getBigDecimal("amount")).thenReturn(testTransaction.getAmount());
    when(mockResultSet.getBigDecimal("balance_after"))
        .thenReturn(testTransaction.getBalanceAfter());
    when(mockResultSet.getTimestamp("transaction_date"))
        .thenReturn(Timestamp.valueOf(testTransaction.getTransactionDate()));
    when(mockResultSet.getString("description")).thenReturn(testTransaction.getDescription());
    when(mockResultSet.getInt("performed_by_user_id"))
        .thenReturn(testTransaction.getPerformedByUserId());
    when(mockResultSet.getString("status")).thenReturn(testTransaction.getStatus().name());
    when(mockResultSet.getInt("related_account_id")).thenReturn(0);
    when(mockResultSet.getString("reference_number"))
        .thenReturn(testTransaction.getReferenceNumber());
    when(mockResultSet.getString("branch_code")).thenReturn(testTransaction.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Transaction> transactions =
        transactionDAO.findRecentTransactions(testTransaction.getAccountId(), 1);

    assertFalse(transactions.isEmpty());
    assertEquals(1, transactions.size());
    verify(mockPreparedStatement, times(1)).setInt(1, testTransaction.getAccountId());
    verify(mockPreparedStatement, times(1)).setInt(2, 1);
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(2)).next();
    verify(mockConnection, times(1)).close();
  }
}
