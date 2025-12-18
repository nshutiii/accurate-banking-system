package com.accuratebank.dao;

import com.accuratebank.model.Customer;
import com.accuratebank.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementation of CustomerDAO for PostgreSQL */
public class CustomerDAOImpl implements CustomerDAO {

  private static final String TABLE_NAME = "customers";
  private static final String COLUMN_CUSTOMER_ID = "customer_id";
  private static final String COLUMN_FIRST_NAME = "first_name";
  private static final String COLUMN_LAST_NAME = "last_name";
  private static final String COLUMN_DATE_OF_BIRTH = "date_of_birth";
  private static final String COLUMN_NATIONAL_ID = "national_id";
  private static final String COLUMN_EMAIL = "email";
  private static final String COLUMN_PHONE_NUMBER = "phone_number";
  private static final String COLUMN_ADDRESS = "address";
  private static final String COLUMN_CITY = "city";
  private static final String COLUMN_COUNTRY = "country";
  private static final String COLUMN_REGISTERED_AT = "registered_at";
  private static final String COLUMN_BRANCH_CODE = "branch_code";

  @Override
  public Customer create(Customer customer) throws SQLException {
    String sql =
        "INSERT INTO "
            + TABLE_NAME
            + " ("
            + COLUMN_FIRST_NAME
            + ", "
            + COLUMN_LAST_NAME
            + ", "
            + COLUMN_DATE_OF_BIRTH
            + ", "
            + COLUMN_NATIONAL_ID
            + ", "
            + COLUMN_EMAIL
            + ", "
            + COLUMN_PHONE_NUMBER
            + ", "
            + COLUMN_ADDRESS
            + ", "
            + COLUMN_CITY
            + ", "
            + COLUMN_COUNTRY
            + ", "
            + COLUMN_BRANCH_CODE
            + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "RETURNING "
            + COLUMN_CUSTOMER_ID
            + ", "
            + COLUMN_REGISTERED_AT;

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, customer.getFirstName());
      stmt.setString(2, customer.getLastName());
      stmt.setDate(3, Date.valueOf(customer.getDateOfBirth()));
      stmt.setString(4, customer.getNationalId());
      stmt.setString(5, customer.getEmail());
      stmt.setString(6, customer.getPhoneNumber());
      stmt.setString(7, customer.getAddress());
      stmt.setString(8, customer.getCity());
      stmt.setString(9, customer.getCountry());
      stmt.setString(10, customer.getBranchCode());

      ResultSet rs = stmt.executeQuery();
      if (rs.next()) {
        customer.setCustomerId(rs.getInt(COLUMN_CUSTOMER_ID));
        customer.setRegisteredAt(rs.getTimestamp(COLUMN_REGISTERED_AT).toLocalDateTime());
      }

      return customer;
    }
  }

  @Override
  public Optional<Customer> findById(Integer customerId) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_CUSTOMER_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, customerId);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToCustomer(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public Optional<Customer> findByNationalId(String nationalId) throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " WHERE " + COLUMN_NATIONAL_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, nationalId);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapResultSetToCustomer(rs));
      }
      return Optional.empty();
    }
  }

  @Override
  public void update(Customer customer) throws SQLException {
    String sql =
        "UPDATE "
            + TABLE_NAME
            + " SET "
            + COLUMN_FIRST_NAME
            + " = ?, "
            + COLUMN_LAST_NAME
            + " = ?, "
            + COLUMN_DATE_OF_BIRTH
            + " = ?, "
            + COLUMN_NATIONAL_ID
            + " = ?, "
            + COLUMN_EMAIL
            + " = ?, "
            + COLUMN_PHONE_NUMBER
            + " = ?, "
            + COLUMN_ADDRESS
            + " = ?, "
            + COLUMN_CITY
            + " = ?, "
            + COLUMN_COUNTRY
            + " = ?, "
            + COLUMN_BRANCH_CODE
            + " = ? WHERE "
            + COLUMN_CUSTOMER_ID
            + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, customer.getFirstName());
      stmt.setString(2, customer.getLastName());
      stmt.setDate(3, Date.valueOf(customer.getDateOfBirth()));
      stmt.setString(4, customer.getNationalId());
      stmt.setString(5, customer.getEmail());
      stmt.setString(6, customer.getPhoneNumber());
      stmt.setString(7, customer.getAddress());
      stmt.setString(8, customer.getCity());
      stmt.setString(9, customer.getCountry());
      stmt.setString(10, customer.getBranchCode());
      stmt.setInt(11, customer.getCustomerId());

      stmt.executeUpdate();
    }
  }

  @Override
  public void delete(Integer customerId) throws SQLException {
    String sql = "DELETE FROM " + TABLE_NAME + " WHERE " + COLUMN_CUSTOMER_ID + " = ?";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setInt(1, customerId);
      stmt.executeUpdate();
    }
  }

  @Override
  public List<Customer> findAll() throws SQLException {
    String sql = "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COLUMN_CUSTOMER_ID;
    List<Customer> customers = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

      while (rs.next()) {
        customers.add(mapResultSetToCustomer(rs));
      }
    }

    return customers;
  }

  @Override
  public List<Customer> findByBranch(String branchCode) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE "
            + COLUMN_BRANCH_CODE
            + " = ? ORDER BY "
            + COLUMN_CUSTOMER_ID;
    List<Customer> customers = new ArrayList<>();

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, branchCode);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        customers.add(mapResultSetToCustomer(rs));
      }
    }

    return customers;
  }

  @Override
  public List<Customer> searchByName(String searchTerm) throws SQLException {
    String sql =
        "SELECT * FROM "
            + TABLE_NAME
            + " WHERE LOWER("
            + COLUMN_FIRST_NAME
            + ") LIKE ? OR LOWER("
            + COLUMN_LAST_NAME
            + ") LIKE ? "
            + "ORDER BY "
            + COLUMN_FIRST_NAME
            + ", "
            + COLUMN_LAST_NAME;
    List<Customer> customers = new ArrayList<>();
    String searchPattern = "%" + searchTerm.toLowerCase() + "%";

    try (Connection conn = DatabaseConnection.getInstance().getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, searchPattern);
      stmt.setString(2, searchPattern);
      ResultSet rs = stmt.executeQuery();

      while (rs.next()) {
        customers.add(mapResultSetToCustomer(rs));
      }
    }

    return customers;
  }

  /** Helper method to map ResultSet to Customer object */
  private static Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
    Customer customer = new Customer();
    customer.setCustomerId(rs.getInt(COLUMN_CUSTOMER_ID));
    customer.setFirstName(rs.getString(COLUMN_FIRST_NAME));
    customer.setLastName(rs.getString(COLUMN_LAST_NAME));

    Date dob = rs.getDate(COLUMN_DATE_OF_BIRTH);
    if (dob != null) {
      customer.setDateOfBirth(dob.toLocalDate());
    }

    customer.setNationalId(rs.getString(COLUMN_NATIONAL_ID));
    customer.setEmail(rs.getString(COLUMN_EMAIL));
    customer.setPhoneNumber(rs.getString(COLUMN_PHONE_NUMBER));
    customer.setAddress(rs.getString(COLUMN_ADDRESS));
    customer.setCity(rs.getString(COLUMN_CITY));
    customer.setCountry(rs.getString(COLUMN_COUNTRY));
    customer.setBranchCode(rs.getString(COLUMN_BRANCH_CODE));

    Timestamp registeredAt = rs.getTimestamp(COLUMN_REGISTERED_AT);
    if (registeredAt != null) {
      customer.setRegisteredAt(registeredAt.toLocalDateTime());
    }

    return customer;
  }
}
