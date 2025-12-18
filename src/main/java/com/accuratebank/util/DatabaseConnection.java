package com.accuratebank.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Utility class for managing PostgreSQL database connections */
public class DatabaseConnection {
  private static DatabaseConnection instance;
  private String dbUrl;
  private String dbUser;
  private String dbPassword;

  private DatabaseConnection() {
    loadDatabaseProperties();
  }

  public static synchronized DatabaseConnection getInstance() {
    if (instance == null) {
      instance = new DatabaseConnection();
    }
    return instance;
  }

  /** Load database configuration from properties file */
  private void loadDatabaseProperties() {
    Properties props = new Properties();
    try (InputStream input =
        DatabaseConnection.class.getClassLoader().getResourceAsStream("database.properties")) {
      if (input != null) {
        props.load(input);
        dbUrl = props.getProperty("db.url", "jdbc:postgresql://localhost:5432/accurate_banking");
        dbUser = props.getProperty("db.user", "postgres");
        dbPassword = props.getProperty("db.password", "postgres");
      } else {
        // Default configuration if properties file not found
        dbUrl = "jdbc:postgresql://localhost:5432/accurate_banking";
        dbUser = "postgres";
        dbPassword = "postgres";
      }
    } catch (IOException e) {
      System.err.println("Warning: Could not load database.properties. Using defaults.");
      dbUrl = "jdbc:postgresql://localhost:5432/accurate_banking";
      dbUser = "postgres";
      dbPassword = "postgres";
    }
  }

  /**
   * Get a database connection
   *
   * @return Connection object
   * @throws SQLException if connection fails
   */
  public Connection getConnection() throws SQLException {
    try {
      Class.forName("org.postgresql.Driver");
      return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    } catch (ClassNotFoundException e) {
      throw new SQLException("PostgreSQL JDBC Driver not found", e);
    }
  }

  /**
   * Test database connectivity
   *
   * @return true if connection successful, false otherwise
   */
  public boolean testConnection() {
    try (Connection conn = getConnection()) {
      return conn != null && !conn.isClosed();
    } catch (SQLException e) {
      System.err.println("Database connection test failed: " + e.getMessage());
      return false;
    }
  }

  /**
   * Close a database connection
   *
   * @param conn Connection to close
   */
  public static void closeConnection(Connection conn) {
    if (conn != null) {
      try {
        conn.close();
      } catch (SQLException e) {
        System.err.println("Error closing connection: " + e.getMessage());
      }
    }
  }
}
