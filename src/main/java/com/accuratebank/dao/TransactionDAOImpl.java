package com.accuratebank.dao;

import com.accuratebank.model.Transaction;
import com.accuratebank.model.enums.TransactionStatus;
import com.accuratebank.model.enums.TransactionType;
import com.accuratebank.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementation of TransactionDAO for PostgreSQL */
public class TransactionDAOImpl implements TransactionDAO {

  private static final String TABLE_NAME = "transactions";
  private static final String COLUMN_TRANSACTION_ID = "transaction_id";
  private static final String COLUMN_ACCOUNT_ID = "account_id";
  private static final String COLUMN_TRANSACTION_TYPE = "transaction_type";
  private static final String COLUMN_AMOUNT = "amount";
  private static final String COLUMN_BALANCE_AFTER = "balance_after";
  private static final String COLUMN_TRANSACTION_DATE = "transaction_date";
  private static final String COLUMN_DESCRIPTION = "description";
  private static final String COLUMN_PERFORMED_BY_USER_ID = "performed_by_user_id";
  private static final String COLUMN_STATUS = "status";
  private static final String COLUMN_RELATED_ACCOUNT_ID = "related_account_id";
  private static final String COLUMN_REFERENCE_NUMBER = "reference_number";
  private static final String COLUMN_BRANCH_CODE = "branch_code";

  @Override
  public Transaction create(Transaction transaction) throws SQLException {
    String sql =
        "INSERT INTO "
            + TABLE_NAME
            + " ("
            + COLUMN_ACCOUNT_ID
            + ", "
            + COLUMN_TRANSACTION_TYPE
            + ", "
            + COLUMN_AMOUNT
            + ", "
            + COLUMN_BALANCE_AFTER
            + ", "
            + COLUMN_DESCRIPTION
            + ", "
            + COLUMN_PERFORMED_BY_USER_ID
            + ", "
            + COLUMN_STATUS
            + ", "
            + COLUMN_RELATED_ACCOUNT_ID
            + ", "
            + COLUMN_REFERENCE_NUMBER
            + ", "
            + COLUMN_BRANCH_CODE
            + ") "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING "
            + COLUMN_TRANSACTION_ID
            + ", "
            + COLUMN_TRANSACTION_DATE;

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, transaction.getAccountId());
      stmt.setString(2, transaction.getTransactionType().name());
      stmt.setBigDecimal(3, transaction.getAmount());
      stmt.setBigDecimal(4, transaction.getBalanceAfter());
      stmt.setString(5, transaction.getDescription());

      if (transaction.getPerformedByUserId() != null) {
        stmt.setInt(6, transaction.getPerformedByUserId());
      } else {
        stmt.setNull(6, Types.INTEGER);
      }

      stmt.setString(7, transaction.getStatus().name());

      if (transaction.getRelatedAccountId() != null) {
        stmt.setInt(8, transaction.getRelatedAccountId());
      } else {
        stmt.setNull(8, Types.INTEGER);
      }

      stmt.setString(9, transaction.getReferenceNumber());
      stmt.setString(10, transaction.getBranchCode());

      ResultSet rs = stmt.executeQuery();
      if (rs.next()) {
        transaction.setTransactionId(rs.getInt(COLUMN_TRANSACTION_ID));
        transaction.setTransactionDate(rs.getTimestamp(COLUMN_TRANSACTION_DATE).toLocalDateTime());
      }

      return transaction;
    }
  }

  @Override
  public Optional<Transaction> findById(Integer transactionId) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_TRANSACTION_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, transactionId);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToTransaction(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public Optional<Transaction> findByReferenceNumber(String referenceNumber) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_REFERENCE_NUMBER + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, referenceNumber);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToTransaction(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public List<Transaction> findByAccountId(Integer accountId) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_ACCOUNT_ID
            + " = ? ORDER BY "
            + COLUMN_TRANSACTION_DATE
            + " DESC";
    List<Transaction> transactions = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, accountId);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        transactions.add(mapResultSetToTransaction(rs));
      }
    }

    return transactions;
  }

  @Override
  public List<Transaction> findByAccountIdAndDateRange(
      Integer accountId, LocalDateTime startDate, LocalDateTime endDate) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_ACCOUNT_ID
            + " = ? AND "
            + COLUMN_TRANSACTION_DATE
            + " BETWEEN ? AND ? "
            + "ORDER BY "
            + COLUMN_TRANSACTION_DATE
            + " DESC";
    List<Transaction> transactions = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, accountId);
      stmt.setTimestamp(2, Timestamp.valueOf(startDate));
      stmt.setTimestamp(3, Timestamp.valueOf(endDate));
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        transactions.add(mapResultSetToTransaction(rs));
      }
    }

    return transactions;
  }

  @Override
  public List<Transaction> findByBranch(String branchCode) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_BRANCH_CODE
            + " = ? ORDER BY "
            + COLUMN_TRANSACTION_DATE
            + " DESC";
    List<Transaction> transactions = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, branchCode);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        transactions.add(mapResultSetToTransaction(rs));
      }
    }

    return transactions;
  }

  @Override
  public List<Transaction> findAll() throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_TRANSACTION_DATE + " DESC";
    List<Transaction> transactions = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

      while (rs.next()) {
        transactions.add(mapResultSetToTransaction(rs));
      }
    }

    return transactions;
  }

  @Override
  public List<Transaction> findRecentTransactions(Integer accountId, int limit)
      throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_ACCOUNT_ID
            + " = ? ORDER BY "
            + COLUMN_TRANSACTION_DATE
            + " DESC LIMIT ?";
    List<Transaction> transactions = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, accountId);
      stmt.setInt(2, limit);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        transactions.add(mapResultSetToTransaction(rs));
      }
    }

    return transactions;
  }

  /** Helper method to map ResultSet to Transaction object */
  private static Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
    Transaction transaction = new Transaction();
    transaction.setTransactionId(rs.getInt(COLUMN_TRANSACTION_ID));
    transaction.setAccountId(rs.getInt(COLUMN_ACCOUNT_ID));
    transaction.setTransactionType(TransactionType.valueOf(rs.getString(COLUMN_TRANSACTION_TYPE)));
    transaction.setAmount(rs.getBigDecimal(COLUMN_AMOUNT));
    transaction.setBalanceAfter(rs.getBigDecimal(COLUMN_BALANCE_AFTER));
    transaction.setDescription(rs.getString(COLUMN_DESCRIPTION));
    transaction.setStatus(TransactionStatus.valueOf(rs.getString(COLUMN_STATUS)));
    transaction.setReferenceNumber(rs.getString(COLUMN_REFERENCE_NUMBER));
    transaction.setBranchCode(rs.getString(COLUMN_BRANCH_CODE));

    int performedByUserId = rs.getInt(COLUMN_PERFORMED_BY_USER_ID);
    if (!rs.wasNull()) {
      transaction.setPerformedByUserId(performedByUserId);
    }

    int relatedAccountId = rs.getInt(COLUMN_RELATED_ACCOUNT_ID);
    if (!rs.wasNull()) {
      transaction.setRelatedAccountId(relatedAccountId);
    }

    Timestamp transactionDate = rs.getTimestamp(COLUMN_TRANSACTION_DATE);
    if (transactionDate != null) {
      transaction.setTransactionDate(transactionDate.toLocalDateTime());
    }

    return transaction;
  }
}
