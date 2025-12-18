package com.accuratebank.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PasswordFixer {

  public static void main(String[] args) {
    System.out.println("Starting Password Fixer...");

    try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
      if (conn == null) {
        System.err.println("Failed to connect to db.");
        return;
      }

      String sql = "SELECT user_id, username, password_hash FROM users";
      try (PreparedStatement pstmt = conn.prepareStatement(sql);
          ResultSet rs = pstmt.executeQuery()) {

        while (rs.next()) {
          int userId = rs.getInt("user_id");
          String username = rs.getString("username");
          String currentHash = rs.getString("password_hash");

          System.out.println("Checking user: " + username + " (Hash: " + currentHash + ")");

          if (currentHash == null || currentHash.startsWith("$2a$")) {
            System.out.println(
                "Hashed/Null password found for user: "
                    + username
                    + ". Resetting to plain text...");

            // Default password logic (Plain text per user request)
            String newPassword = username + "123"; // e.g. admin -> admin123

            updatePassword(conn, userId, newPassword);
            System.out.println(
                "Updated password for " + username + " to default (plain text): " + newPassword);
          } else {
            System.out.println("Hash looks valid.");
          }
        }
      }

    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  private static void updatePassword(Connection conn, int userId, String newHash)
      throws SQLException {
    try (PreparedStatement updateStmt =
        conn.prepareStatement("UPDATE users SET password_hash = ? WHERE user_id = ?")) {
      updateStmt.setString(1, newHash);
      updateStmt.setInt(2, userId);
      updateStmt.executeUpdate();
    }
  }
}
