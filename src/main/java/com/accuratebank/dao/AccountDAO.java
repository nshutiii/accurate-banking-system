package com.accuratebank.dao;

import com.accuratebank.model.Account;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Data Access Object interface for Account operations */
public interface AccountDAO {

  /** Create a new account */
  Account create(Account account) throws SQLException;

  /** Find account by ID */
  Optional<Account> findById(Integer accountId) throws SQLException;

  /** Find account by account number */
  Optional<Account> findByAccountNumber(String accountNumber) throws SQLException;

  /** Update existing account */
  void update(Account account) throws SQLException;

  /** Delete account by ID */
  void delete(Integer accountId) throws SQLException;

  /** Get all accounts */
  List<Account> findAll() throws SQLException;

  /** Find accounts by customer ID */
  List<Account> findByCustomerId(Integer customerId) throws SQLException;

  /** Find accounts by branch */
  List<Account> findByBranch(String branchCode) throws SQLException;

  /** Update account balance */
  void updateBalance(Integer accountId, BigDecimal newBalance) throws SQLException;

  /** Get total balance for a customer across all accounts */
  BigDecimal getTotalBalanceByCustomer(Integer customerId) throws SQLException;
}
