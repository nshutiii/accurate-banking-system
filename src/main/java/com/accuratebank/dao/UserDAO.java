package com.accuratebank.dao;

import com.accuratebank.model.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Data Access Object interface for User operations */
public interface UserDAO {

  /** Find user by username */
  Optional<User> findByUsername(String username) throws SQLException;

  /** Find user by ID */
  Optional<User> findById(Integer userId) throws SQLException;

  /** Create a new user */
  User create(User user) throws SQLException;

  /** Update existing user */
  void update(User user) throws SQLException;

  /** Delete user by ID */
  void delete(Integer userId) throws SQLException;

  /** Get all users */
  List<User> findAll() throws SQLException;

  /** Find users by branch */
  List<User> findByBranch(String branchCode) throws SQLException;

  /** Update last login timestamp */
  void updateLastLogin(Integer userId) throws SQLException;
}
