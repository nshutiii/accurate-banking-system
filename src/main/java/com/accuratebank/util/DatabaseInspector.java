package com.accuratebank.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.io.FileWriter;
import java.io.IOException;

public class DatabaseInspector {

  public static void main(String[] args) {
    try (FileWriter writer = new FileWriter("inspection_results.txt")) {
      writer.write("Starting Database Inspection for 'accurate_banking_system_db'...\n");

      try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
        if (conn == null) {
          writer.write("Failed to connect to the database.\n");
          return;
        }

        DatabaseMetaData metaData = conn.getMetaData();
        writer.write("Connected to: " + metaData.getURL() + "\n");
        writer.write("User: " + metaData.getUserName() + "\n");

        String[] types = { "TABLE" };
        ResultSet tables = metaData.getTables(null, null, "%", types);

        writer.write("\n--- TABLES FOUND ---\n");
        List<String> tableList = new ArrayList<>();
        while (tables.next()) {
          String tableName = tables.getString("TABLE_NAME");
          tableList.add(tableName);
          writer.write("Table: " + tableName + "\n");
        }

        writer.write("\n--- TABLE DETAILS ---\n");
        for (String table : tableList) {
          writer.write("Schema for table: " + table + "\n");
          ResultSet columns = metaData.getColumns(null, null, table, null);
          while (columns.next()) {
            String columnName = columns.getString("COLUMN_NAME");
            String columnType = columns.getString("TYPE_NAME");
            int columnSize = columns.getInt("COLUMN_SIZE");
            writer.write(String.format("  - %-20s (%s, %d)%n", columnName, columnType, columnSize));
          }

          // Count rows
          try (Statement stmt = conn.createStatement();
              ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            if (rs.next()) {
              writer.write("  Row Count: " + rs.getInt(1) + "\n");
            }
          } catch (SQLException e) {
            writer.write("  Could not count rows: " + e.getMessage() + "\n");
          }
          writer.write("\n");
        }

      } catch (SQLException e) {
        writer.write("Database Inspection Error: " + e.getMessage() + "\n");
        for (StackTraceElement ste : e.getStackTrace()) {
          writer.write(ste.toString() + "\n");
        }
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
