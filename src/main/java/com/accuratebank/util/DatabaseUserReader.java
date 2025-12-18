package com.accuratebank.util;

import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseUserReader {

  public static void main(String[] args) {
    System.out.println("Reading users from the database...");

    try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
      if (conn == null) {
        System.err.println("Failed to connect to the database.");
        return;
      }

      List<User> users = getAllUsers(conn);

      if (users.isEmpty()) {
        System.out.println("No users found in the database.");
      } else {
        System.out.println("-------------------------------------------------");
        System.out.printf("%-20s | %-30s%n", "Username", "Password (from password_hash column)");
        System.out.println("-------------------------------------------------");
        for (User user : users) {
          System.out.printf("%-20s | %-30s%n", user.getUsername(), user.getPasswordHash());
        }
        System.out.println("-------------------------------------------------");
      }

    } catch (SQLException e) {
      System.err.println("Error reading users from the database: " + e.getMessage());
      e.printStackTrace();
    }
  }

  private static List<User> getAllUsers(Connection conn) throws SQLException {
    List<User> users = new ArrayList<>();
    String sql = "SELECT user_id, username, password_hash, role, is_active, last_login FROM users";

    try (PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery()) {

      while (rs.next()) {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setActive(rs.getBoolean("is_active"));
        if (rs.getTimestamp("last_login") != null) {
          user.setLastLogin(rs.getTimestamp("last_login").toLocalDateTime());
        }
        users.add(user);
      }
    }
    return users;
  }
}
