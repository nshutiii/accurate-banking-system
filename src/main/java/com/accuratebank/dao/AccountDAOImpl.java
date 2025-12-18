package com.accuratebank.dao;

import com.accuratebank.model.Account;
import com.accuratebank.model.enums.AccountStatus;
import com.accuratebank.model.enums.AccountType;
import com.accuratebank.util.DatabaseConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementation of AccountDAO for PostgreSQL */
public class AccountDAOImpl implements AccountDAO {

  private static final String TABLE_NAME = "accounts";
  private static final String COLUMN_ACCOUNT_ID = "account_id";
  private static final String COLUMN_ACCOUNT_NUMBER = "account_number";
  private static final String COLUMN_CUSTOMER_ID = "customer_id";
  private static final String COLUMN_ACCOUNT_TYPE = "account_type";
  private static final String COLUMN_BALANCE = "balance";
  private static final String COLUMN_CURRENCY = "currency";
  private static final String COLUMN_STATUS = "status";
  private static final String COLUMN_OPENED_AT = "opened_at";
  private static final String COLUMN_CLOSED_AT = "closed_at";
  private static final String COLUMN_BRANCH_CODE = "branch_code";
  private static final String COLUMN_INTEREST_RATE = "interest_rate";

  @Override
  public Account create(Account account) throws SQLException {
    String sql =
        "INSERT INTO "
            + TABLE_NAME
            + " ("
            + COLUMN_ACCOUNT_NUMBER
            + ", "
            + COLUMN_CUSTOMER_ID
            + ", "
            + COLUMN_ACCOUNT_TYPE
            + ", "
            + COLUMN_BALANCE
            + ", "
            + COLUMN_CURRENCY
            + ", "
            + COLUMN_STATUS
            + ", "
            + COLUMN_BRANCH_CODE
            + ", "
            + COLUMN_INTEREST_RATE
            + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
            + "RETURNING "
            + COLUMN_ACCOUNT_ID
            + ", "
            + COLUMN_OPENED_AT;

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, account.getAccountNumber());
      stmt.setInt(2, account.getCustomerId());
      stmt.setString(3, account.getAccountType().name()); // Convert Enum to String
      stmt.setBigDecimal(4, account.getBalance());
      stmt.setString(5, account.getCurrency());
      stmt.setString(6, account.getStatus().name()); // Convert Enum to String
      stmt.setString(7, account.getBranchCode());
      stmt.setBigDecimal(8, account.getInterestRate());

      ResultSet rs = stmt.executeQuery();
      if (rs.next()) {
        account.setAccountId(rs.getInt(COLUMN_ACCOUNT_ID));
        account.setOpenedAt(rs.getTimestamp(COLUMN_OPENED_AT).toLocalDateTime());
      }

      return account;
    }
  }

  @Override
  public Optional<Account> findById(Integer accountId) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_ACCOUNT_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, accountId);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToAccount(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public Optional<Account> findByAccountNumber(String accountNumber) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_ACCOUNT_NUMBER + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, accountNumber);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToAccount(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public void update(Account account) throws SQLException {
    String sql =
        "UPDATE "
            + TABLE_NAME
            + " SET "
            + COLUMN_ACCOUNT_NUMBER
            + " = ?, "
            + COLUMN_CUSTOMER_ID
            + " = ?, "
            + COLUMN_ACCOUNT_TYPE
            + " = ?, "
            + COLUMN_BALANCE
            + " = ?, "
            + COLUMN_CURRENCY
            + " = ?, "
            + COLUMN_STATUS
            + " = ?, "
            + COLUMN_BRANCH_CODE
            + " = ?, "
            + COLUMN_INTEREST_RATE
            + " = ? "
            + "WHERE "
            + COLUMN_ACCOUNT_ID
            + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, account.getAccountNumber());
      stmt.setInt(2, account.getCustomerId());
      stmt.setString(3, account.getAccountType().name()); // Convert Enum to String
      stmt.setBigDecimal(4, account.getBalance());
      stmt.setString(5, account.getCurrency());
      stmt.setString(6, account.getStatus().name()); // Convert Enum to String
      stmt.setString(7, account.getBranchCode());
      stmt.setBigDecimal(8, account.getInterestRate());
      stmt.setInt(9, account.getAccountId());

      stmt.executeUpdate();
    }
  }

  @Override
  public void delete(Integer accountId) throws SQLException {
    String sql = "DELETE FROM " + TABLE_NAME + " WHERE " + COLUMN_ACCOUNT_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, accountId);
      stmt.executeUpdate();
    }
  }

  @Override
  public List<Account> findAll() throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_ACCOUNT_ID;
    List<Account> accounts = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

      while (rs.next()) {
        accounts.add(mapResultSetToAccount(rs));
      }
    }

    return accounts;
  }

  @Override
  public List<Account> findByCustomerId(Integer customerId) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_CUSTOMER_ID
            + " = ? ORDER BY "
            + COLUMN_ACCOUNT_ID;
    List<Account> accounts = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, customerId);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        accounts.add(mapResultSetToAccount(rs));
      }
    }

    return accounts;
  }

  @Override
  public List<Account> findByBranch(String branchCode) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_BRANCH_CODE
            + " = ? ORDER BY "
            + COLUMN_ACCOUNT_ID;
    List<Account> accounts = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, branchCode);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        accounts.add(mapResultSetToAccount(rs));
      }
    }

    return accounts;
  }

  @Override
  public void updateBalance(Integer accountId, BigDecimal newBalance) throws SQLException {
    String sql =
        "UPDATE "
            + TABLE_NAME
            + " SET "
            + COLUMN_BALANCE
            + " = ? WHERE "
            + COLUMN_ACCOUNT_ID
            + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setBigDecimal(1, newBalance);
      stmt.setInt(2, accountId);
      stmt.executeUpdate();
    }
  }

  @Override
  public BigDecimal getTotalBalanceByCustomer(Integer customerId) throws SQLException {
    String sql =
        "SELECT COALESCE(SUM("
            + COLUMN_BALANCE
            + "), 0) as total FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_CUSTOMER_ID
            + " = ? AND "
            + COLUMN_STATUS
            + " = '"
            + AccountStatus.ACTIVE.name()
            + "' AND "
            + COLUMN_ACCOUNT_TYPE
            + " != '"
            + AccountType.LOAN.name()
            + "'";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, customerId);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return rs.getBigDecimal("total");
      }
      return BigDecimal.ZERO;
    }
  }

  /** Helper method to map ResultSet to Account object */
  private static Account mapResultSetToAccount(ResultSet rs) throws SQLException {
    Account account = new Account();
    account.setAccountId(rs.getInt(COLUMN_ACCOUNT_ID));
    account.setAccountNumber(rs.getString(COLUMN_ACCOUNT_NUMBER));
    account.setCustomerId(rs.getInt(COLUMN_CUSTOMER_ID));
    account.setAccountType(
        AccountType.valueOf(rs.getString(COLUMN_ACCOUNT_TYPE))); // Convert String to Enum
    account.setBalance(rs.getBigDecimal(COLUMN_BALANCE));
    account.setCurrency(rs.getString(COLUMN_CURRENCY));
    account.setStatus(AccountStatus.valueOf(rs.getString(COLUMN_STATUS))); // Convert String to Enum
    account.setBranchCode(rs.getString(COLUMN_BRANCH_CODE));
    account.setInterestRate(rs.getBigDecimal(COLUMN_INTEREST_RATE));

    Timestamp openedAt = rs.getTimestamp(COLUMN_OPENED_AT);
    if (openedAt != null) {
      account.setOpenedAt(openedAt.toLocalDateTime());
    }

    Timestamp closedAt = rs.getTimestamp(COLUMN_CLOSED_AT);
    if (closedAt != null) {
      account.setClosedAt(closedAt.toLocalDateTime());
    }

    return account;
  }
}
