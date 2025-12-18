package com.accuratebank.dao;

import com.accuratebank.model.Transaction;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Data Access Object interface for Transaction operations */
public interface TransactionDAO {

  /** Create a new transaction */
  Transaction create(Transaction transaction) throws SQLException;

  /** Find transaction by ID */
  Optional<Transaction> findById(Integer transactionId) throws SQLException;

  /** Find transaction by reference number */
  Optional<Transaction> findByReferenceNumber(String referenceNumber) throws SQLException;

  /** Get all transactions for an account */
  List<Transaction> findByAccountId(Integer accountId) throws SQLException;

  /** Get transactions for an account within date range */
  List<Transaction> findByAccountIdAndDateRange(
      Integer accountId, LocalDateTime startDate, LocalDateTime endDate) throws SQLException;

  /** Get all transactions by branch */
  List<Transaction> findByBranch(String branchCode) throws SQLException;

  /** Get all transactions */
  List<Transaction> findAll() throws SQLException;

  /** Get recent transactions (last N transactions) */
  List<Transaction> findRecentTransactions(Integer accountId, int limit) throws SQLException;
}
