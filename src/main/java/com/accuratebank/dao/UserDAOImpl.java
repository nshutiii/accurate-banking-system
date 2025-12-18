package com.accuratebank.dao;

import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import com.accuratebank.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementation of UserDAO for PostgreSQL */
public class UserDAOImpl implements UserDAO {

  private static final String TABLE_NAME = "users";
  private static final String COLUMN_USER_ID = "user_id";
  private static final String COLUMN_USERNAME = "username";
  private static final String COLUMN_PASSWORD_HASH = "password_hash";
  private static final String COLUMN_ROLE = "role";
  private static final String COLUMN_FULL_NAME = "full_name";
  private static final String COLUMN_EMAIL = "email";
  private static final String COLUMN_BRANCH_CODE = "branch_code";
  private static final String COLUMN_IS_ACTIVE = "is_active";
  private static final String COLUMN_CREATED_AT = "created_at";
  private static final String COLUMN_LAST_LOGIN = "last_login";

  @Override
  public Optional<User> findByUsername(String username) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_USERNAME + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, username);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToUser(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public Optional<User> findById(Integer userId) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_USER_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, userId);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToUser(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public User create(User user) throws SQLException {
    String sql =
        "INSERT INTO "
            + TABLE_NAME
            + " ("
            + COLUMN_USERNAME
            + ", "
            + COLUMN_PASSWORD_HASH
            + ", "
            + COLUMN_ROLE
            + ", "
            + COLUMN_FULL_NAME
            + ", "
            + COLUMN_EMAIL
            + ", "
            + COLUMN_BRANCH_CODE
            + ", "
            + COLUMN_IS_ACTIVE
            + ") VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING "
            + COLUMN_USER_ID
            + ", "
            + COLUMN_CREATED_AT;

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, user.getUsername());
      stmt.setString(2, user.getPasswordHash());
      stmt.setString(3, user.getRole().name());
      stmt.setString(4, user.getFullName());
      stmt.setString(5, user.getEmail());
      stmt.setString(6, user.getBranchCode());
      stmt.setBoolean(7, user.isActive());

      ResultSet rs = stmt.executeQuery();
      if (rs.next()) {
        user.setUserId(rs.getInt(COLUMN_USER_ID));
        user.setCreatedAt(rs.getTimestamp(COLUMN_CREATED_AT).toLocalDateTime());
      }

      return user;
    }
  }

  @Override
  public void update(User user) throws SQLException {
    String sql =
        "UPDATE "
            + TABLE_NAME
            + " SET "
            + COLUMN_USERNAME
            + " = ?, "
            + COLUMN_PASSWORD_HASH
            + " = ?, "
            + COLUMN_ROLE
            + " = ?, "
            + COLUMN_FULL_NAME
            + " = ?, "
            + COLUMN_EMAIL
            + " = ?, "
            + COLUMN_BRANCH_CODE
            + " = ?, "
            + COLUMN_IS_ACTIVE
            + " = ? WHERE "
            + COLUMN_USER_ID
            + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, user.getUsername());
      stmt.setString(2, user.getPasswordHash());
      stmt.setString(3, user.getRole().name());
      stmt.setString(4, user.getFullName());
      stmt.setString(5, user.getEmail());
      stmt.setString(6, user.getBranchCode());
      stmt.setBoolean(7, user.isActive());
      stmt.setInt(8, user.getUserId());

      stmt.executeUpdate();
    }
  }

  @Override
  public void delete(Integer userId) throws SQLException {
    String sql = "DELETE FROM " + TABLE_NAME + " WHERE " + COLUMN_USER_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, userId);
      stmt.executeUpdate();
    }
  }

  @Override
  public List<User> findAll() throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_USER_ID;
    List<User> users = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

      while (rs.next()) {
        users.add(mapResultSetToUser(rs));
      }
    }

    return users;
  }

  @Override
  public List<User> findByBranch(String branchCode) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_BRANCH_CODE
            + " = ? ORDER BY "
            + COLUMN_USER_ID;
    List<User> users = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, branchCode);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        users.add(mapResultSetToUser(rs));
      }
    }

    return users;
  }

  @Override
  public void updateLastLogin(Integer userId) throws SQLException {
    String sql =
        "UPDATE "
            + TABLE_NAME
            + " SET "
            + COLUMN_LAST_LOGIN
            + " = CURRENT_TIMESTAMP WHERE "
            + COLUMN_USER_ID
            + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, userId);
      stmt.executeUpdate();
    }
  }

  /** Helper method to map ResultSet to User object */
  private static User mapResultSetToUser(ResultSet rs) throws SQLException {
    User user = new User();
    user.setUserId(rs.getInt(COLUMN_USER_ID));
    user.setUsername(rs.getString(COLUMN_USERNAME));
    user.setPasswordHash(rs.getString(COLUMN_PASSWORD_HASH));
    user.setRole(Role.valueOf(rs.getString(COLUMN_ROLE)));
    user.setFullName(rs.getString(COLUMN_FULL_NAME));
    user.setEmail(rs.getString(COLUMN_EMAIL));
    user.setBranchCode(rs.getString(COLUMN_BRANCH_CODE));

    Timestamp createdAt = rs.getTimestamp(COLUMN_CREATED_AT);
    if (createdAt != null) {
      user.setCreatedAt(createdAt.toLocalDateTime());
    }

    Timestamp lastLogin = rs.getTimestamp(COLUMN_LAST_LOGIN);
    if (lastLogin != null) {
      user.setLastLogin(lastLogin.toLocalDateTime());
    }

    user.setActive(rs.getBoolean(COLUMN_IS_ACTIVE));

    return user;
  }
}
