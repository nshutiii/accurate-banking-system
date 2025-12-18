package com.accuratebank.dao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.model.Customer;
import com.accuratebank.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CustomerDAOImplTest {

  @Mock private static Connection mockConnection;
  @Mock private static PreparedStatement mockPreparedStatement;
  @Mock private static ResultSet mockResultSet;
  @Mock private static Statement mockStatement; // For findAll

  private CustomerDAOImpl customerDAO;

  private Customer testCustomer;
  private LocalDateTime testTime;

  @Mock private DatabaseConnection mockDatabaseConnectionInstance;

  private static MockedStatic<DatabaseConnection> mockedDatabaseConnection;

  @BeforeAll
  static void setUpBeforeAll() {
    mockedDatabaseConnection = mockStatic(DatabaseConnection.class);
  }

  @AfterAll
  static void tearDownAfterAll() {
    mockedDatabaseConnection.close();
  }

  @BeforeEach
  void setUp() throws SQLException {
    customerDAO = new CustomerDAOImpl();

    testTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

    when(mockDatabaseConnectionInstance.getConnection()).thenReturn(mockConnection);
    mockedDatabaseConnection
        .when(DatabaseConnection::getInstance)
        .thenReturn(mockDatabaseConnectionInstance);

    testCustomer = new Customer();
    testCustomer.setCustomerId(1);
    testCustomer.setFirstName("John");
    testCustomer.setLastName("Doe");
    testCustomer.setDateOfBirth(LocalDate.of(1990, 5, 15));
    testCustomer.setNationalId("123456789012345");
    testCustomer.setEmail("john.doe@example.com");
    testCustomer.setPhoneNumber("123-456-7890");
    testCustomer.setAddress("123 Main St");
    testCustomer.setCity("Anytown");
    testCustomer.setCountry("USA");
    testCustomer.setRegisteredAt(testTime);
    testCustomer.setBranchCode("BR001");
  }

  @Test
  @DisplayName("Should create a new customer successfully")
  void create_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);
    when(mockResultSet.next()).thenReturn(true);
    when(mockResultSet.getInt("customer_id")).thenReturn(testCustomer.getCustomerId());
    when(mockResultSet.getTimestamp("registered_at"))
        .thenReturn(Timestamp.valueOf(testTime.plusHours(1)));
    when(mockResultSet.wasNull()).thenReturn(false);

    Customer newCustomer =
        new Customer(
            "Jane",
            "Smith",
            LocalDate.of(1992, 8, 20),
            "987654321098765",
            "jane.smith@example.com",
            "098-765-4321",
            "456 Oak Ave",
            "Otherville",
            "USA",
            "BR002");
    Customer createdCustomer = customerDAO.create(newCustomer);

    assertNotNull(createdCustomer.getCustomerId());
    assertEquals(testCustomer.getCustomerId(), createdCustomer.getCustomerId());
    assertEquals(testTime.plusHours(1), createdCustomer.getRegisteredAt());

    verify(mockPreparedStatement, times(1)).setString(1, newCustomer.getFirstName());
    verify(mockPreparedStatement, times(1)).setString(2, newCustomer.getLastName());
    verify(mockPreparedStatement, times(1)).setDate(3, Date.valueOf(newCustomer.getDateOfBirth()));
    verify(mockPreparedStatement, times(1)).setString(4, newCustomer.getNationalId());
    verify(mockPreparedStatement, times(1)).setString(5, newCustomer.getEmail());
    verify(mockPreparedStatement, times(1)).setString(6, newCustomer.getPhoneNumber());
    verify(mockPreparedStatement, times(1)).setString(7, newCustomer.getAddress());
    verify(mockPreparedStatement, times(1)).setString(8, newCustomer.getCity());
    verify(mockPreparedStatement, times(1)).setString(9, newCustomer.getCountry());
    verify(mockPreparedStatement, times(1)).setString(10, newCustomer.getBranchCode());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find customer by ID successfully")
  void findById_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("customer_id")).thenReturn(testCustomer.getCustomerId());
    when(mockResultSet.getString("first_name")).thenReturn(testCustomer.getFirstName());
    when(mockResultSet.getString("last_name")).thenReturn(testCustomer.getLastName());
    when(mockResultSet.getDate("date_of_birth"))
        .thenReturn(Date.valueOf(testCustomer.getDateOfBirth()));
    when(mockResultSet.getString("national_id")).thenReturn(testCustomer.getNationalId());
    when(mockResultSet.getString("email")).thenReturn(testCustomer.getEmail());
    when(mockResultSet.getString("phone_number")).thenReturn(testCustomer.getPhoneNumber());
    when(mockResultSet.getString("address")).thenReturn(testCustomer.getAddress());
    when(mockResultSet.getString("city")).thenReturn(testCustomer.getCity());
    when(mockResultSet.getString("country")).thenReturn(testCustomer.getCountry());
    when(mockResultSet.getTimestamp("registered_at"))
        .thenReturn(Timestamp.valueOf(testCustomer.getRegisteredAt()));
    when(mockResultSet.getString("branch_code")).thenReturn(testCustomer.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<Customer> foundCustomer = customerDAO.findById(testCustomer.getCustomerId());

    assertTrue(foundCustomer.isPresent());
    assertEquals(testCustomer.getCustomerId(), foundCustomer.get().getCustomerId());
    verify(mockPreparedStatement, times(1)).setInt(1, testCustomer.getCustomerId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should return empty optional if customer not found by ID")
  void findById_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<Customer> foundCustomer = customerDAO.findById(999);

    assertFalse(foundCustomer.isPresent());
    verify(mockPreparedStatement, times(1)).setInt(1, 999);
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find customer by national ID successfully")
  void findByNationalId_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("customer_id")).thenReturn(testCustomer.getCustomerId());
    when(mockResultSet.getString("first_name")).thenReturn(testCustomer.getFirstName());
    when(mockResultSet.getString("last_name")).thenReturn(testCustomer.getLastName());
    when(mockResultSet.getDate("date_of_birth"))
        .thenReturn(Date.valueOf(testCustomer.getDateOfBirth()));
    when(mockResultSet.getString("national_id")).thenReturn(testCustomer.getNationalId());
    when(mockResultSet.getString("email")).thenReturn(testCustomer.getEmail());
    when(mockResultSet.getString("phone_number")).thenReturn(testCustomer.getPhoneNumber());
    when(mockResultSet.getString("address")).thenReturn(testCustomer.getAddress());
    when(mockResultSet.getString("city")).thenReturn(testCustomer.getCity());
    when(mockResultSet.getString("country")).thenReturn(testCustomer.getCountry());
    when(mockResultSet.getTimestamp("registered_at"))
        .thenReturn(Timestamp.valueOf(testCustomer.getRegisteredAt()));
    when(mockResultSet.getString("branch_code")).thenReturn(testCustomer.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<Customer> foundCustomer = customerDAO.findByNationalId(testCustomer.getNationalId());

    assertTrue(foundCustomer.isPresent());
    assertEquals(testCustomer.getNationalId(), foundCustomer.get().getNationalId());
    verify(mockPreparedStatement, times(1)).setString(1, testCustomer.getNationalId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should return empty optional if customer not found by national ID")
  void findByNationalId_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<Customer> foundCustomer = customerDAO.findByNationalId("NONEXISTENT");

    assertFalse(foundCustomer.isPresent());
    verify(mockPreparedStatement, times(1)).setString(1, "NONEXISTENT");
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should update an existing customer successfully")
  void update_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);
    testCustomer.setFirstName("Jane");
    testCustomer.setEmail("jane.doe@example.com");

    customerDAO.update(testCustomer);

    verify(mockPreparedStatement, times(1)).setString(1, testCustomer.getFirstName());
    verify(mockPreparedStatement, times(1)).setString(2, testCustomer.getLastName());
    verify(mockPreparedStatement, times(1)).setDate(3, Date.valueOf(testCustomer.getDateOfBirth()));
    verify(mockPreparedStatement, times(1)).setString(4, testCustomer.getNationalId());
    verify(mockPreparedStatement, times(1)).setString(5, testCustomer.getEmail());
    verify(mockPreparedStatement, times(1)).setString(6, testCustomer.getPhoneNumber());
    verify(mockPreparedStatement, times(1)).setString(7, testCustomer.getAddress());
    verify(mockPreparedStatement, times(1)).setString(8, testCustomer.getCity());
    verify(mockPreparedStatement, times(1)).setString(9, testCustomer.getCountry());
    verify(mockPreparedStatement, times(1)).setString(10, testCustomer.getBranchCode());
    verify(mockPreparedStatement, times(1)).setInt(11, testCustomer.getCustomerId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should delete a customer successfully")
  void delete_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);

    customerDAO.delete(testCustomer.getCustomerId());

    verify(mockPreparedStatement, times(1)).setInt(1, testCustomer.getCustomerId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find all customers successfully")
  void findAll_success() throws SQLException {
    when(mockConnection.createStatement()).thenReturn(mockStatement);
    when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

    Customer anotherCustomer =
        new Customer(
            "Mike",
            "Brown",
            LocalDate.of(1985, 1, 1),
            "112233445566778",
            "mike.brown@example.com",
            "555-123-4567",
            "789 Pine Ln",
            "Lakeview",
            "USA",
            "BR003");
    anotherCustomer.setCustomerId(2);
    anotherCustomer.setRegisteredAt(testTime.plusHours(1));

    // Mock for two customers - next() will be called three times (true, true,
    // false)
    when(mockResultSet.next()).thenReturn(true, true, false);

    // Stubbing for the first customer (testCustomer)
    when(mockResultSet.getInt("customer_id")).thenReturn(testCustomer.getCustomerId());
    when(mockResultSet.getString("first_name")).thenReturn(testCustomer.getFirstName());
    when(mockResultSet.getString("last_name")).thenReturn(testCustomer.getLastName());
    when(mockResultSet.getDate("date_of_birth"))
        .thenReturn(Date.valueOf(testCustomer.getDateOfBirth()));
    when(mockResultSet.getString("national_id")).thenReturn(testCustomer.getNationalId());
    when(mockResultSet.getString("email")).thenReturn(testCustomer.getEmail());
    when(mockResultSet.getString("phone_number")).thenReturn(testCustomer.getPhoneNumber());
    when(mockResultSet.getString("address")).thenReturn(testCustomer.getAddress());
    when(mockResultSet.getString("city")).thenReturn(testCustomer.getCity());
    when(mockResultSet.getString("country")).thenReturn(testCustomer.getCountry());
    when(mockResultSet.getTimestamp("registered_at"))
        .thenReturn(Timestamp.valueOf(testCustomer.getRegisteredAt()));
    when(mockResultSet.getString("branch_code")).thenReturn(testCustomer.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    // Stubbing for the second customer (anotherCustomer) - subsequent calls
    when(mockResultSet.getInt("customer_id"))
        .thenReturn(testCustomer.getCustomerId())
        .thenReturn(anotherCustomer.getCustomerId());
    when(mockResultSet.getString("first_name"))
        .thenReturn(testCustomer.getFirstName())
        .thenReturn(anotherCustomer.getFirstName());
    when(mockResultSet.getString("last_name"))
        .thenReturn(testCustomer.getLastName())
        .thenReturn(anotherCustomer.getLastName());
    when(mockResultSet.getDate("date_of_birth"))
        .thenReturn(Date.valueOf(testCustomer.getDateOfBirth()))
        .thenReturn(Date.valueOf(anotherCustomer.getDateOfBirth()));
    when(mockResultSet.getString("national_id"))
        .thenReturn(testCustomer.getNationalId())
        .thenReturn(anotherCustomer.getNationalId());
    when(mockResultSet.getString("email"))
        .thenReturn(testCustomer.getEmail())
        .thenReturn(anotherCustomer.getEmail());
    when(mockResultSet.getString("phone_number"))
        .thenReturn(testCustomer.getPhoneNumber())
        .thenReturn(anotherCustomer.getPhoneNumber());
    when(mockResultSet.getString("address"))
        .thenReturn(testCustomer.getAddress())
        .thenReturn(anotherCustomer.getAddress());
    when(mockResultSet.getString("city"))
        .thenReturn(testCustomer.getCity())
        .thenReturn(anotherCustomer.getCity());
    when(mockResultSet.getString("country"))
        .thenReturn(testCustomer.getCountry())
        .thenReturn(anotherCustomer.getCountry());
    when(mockResultSet.getTimestamp("registered_at"))
        .thenReturn(
            Timestamp.valueOf(testCustomer.getRegisteredAt()),
            Timestamp.valueOf(anotherCustomer.getRegisteredAt()));
    when(mockResultSet.getString("branch_code"))
        .thenReturn(testCustomer.getBranchCode())
        .thenReturn(anotherCustomer.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Customer> customers = customerDAO.findAll();

    assertFalse(customers.isEmpty());
    assertEquals(2, customers.size());
    verify(mockStatement, times(1)).executeQuery(anyString());
    verify(mockResultSet, times(3)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find customers by branch successfully")
  void findByBranch_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    // Setup for single customer
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("customer_id")).thenReturn(testCustomer.getCustomerId());
    when(mockResultSet.getString("first_name")).thenReturn(testCustomer.getFirstName());
    when(mockResultSet.getString("last_name")).thenReturn(testCustomer.getLastName());
    when(mockResultSet.getDate("date_of_birth"))
        .thenReturn(Date.valueOf(testCustomer.getDateOfBirth()));
    when(mockResultSet.getString("national_id")).thenReturn(testCustomer.getNationalId());
    when(mockResultSet.getString("email")).thenReturn(testCustomer.getEmail());
    when(mockResultSet.getString("phone_number")).thenReturn(testCustomer.getPhoneNumber());
    when(mockResultSet.getString("address")).thenReturn(testCustomer.getAddress());
    when(mockResultSet.getString("city")).thenReturn(testCustomer.getCity());
    when(mockResultSet.getString("country")).thenReturn(testCustomer.getCountry());
    when(mockResultSet.getTimestamp("registered_at"))
        .thenReturn(Timestamp.valueOf(testCustomer.getRegisteredAt()));
    when(mockResultSet.getString("branch_code")).thenReturn(testCustomer.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Customer> customers = customerDAO.findByBranch(testCustomer.getBranchCode());

    assertFalse(customers.isEmpty());
    assertEquals(1, customers.size());
    assertEquals(testCustomer.getBranchCode(), customers.get(0).getBranchCode());
    verify(mockPreparedStatement, times(1)).setString(1, testCustomer.getBranchCode());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(2)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should search customers by name successfully")
  void searchByName_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

    Customer anotherCustomer =
        new Customer(
            "Mike",
            "Brown",
            LocalDate.of(1985, 1, 1),
            "112233445566778",
            "mike.brown@example.com",
            "555-123-4567",
            "789 Pine Ln",
            "Lakeview",
            "USA",
            "BR003");
    anotherCustomer.setCustomerId(2);
    anotherCustomer.setRegisteredAt(testTime.plusHours(1));

    // Mock for two customers - next() will be called three times (true, true,
    // false)
    when(mockResultSet.next()).thenReturn(true, true, false);

    // Stubbing for the first customer (testCustomer) and then second customer
    // (anotherCustomer)
    when(mockResultSet.getInt("customer_id"))
        .thenReturn(testCustomer.getCustomerId(), anotherCustomer.getCustomerId());
    when(mockResultSet.getString("first_name"))
        .thenReturn(testCustomer.getFirstName(), anotherCustomer.getFirstName());
    when(mockResultSet.getString("last_name"))
        .thenReturn(testCustomer.getLastName(), anotherCustomer.getLastName());
    when(mockResultSet.getDate("date_of_birth"))
        .thenReturn(
            Date.valueOf(testCustomer.getDateOfBirth()),
            Date.valueOf(anotherCustomer.getDateOfBirth()));
    when(mockResultSet.getString("national_id"))
        .thenReturn(testCustomer.getNationalId(), anotherCustomer.getNationalId());
    when(mockResultSet.getString("email"))
        .thenReturn(testCustomer.getEmail(), anotherCustomer.getEmail());
    when(mockResultSet.getString("phone_number"))
        .thenReturn(testCustomer.getPhoneNumber(), anotherCustomer.getPhoneNumber());
    when(mockResultSet.getString("address"))
        .thenReturn(testCustomer.getAddress(), anotherCustomer.getAddress());
    when(mockResultSet.getString("city"))
        .thenReturn(testCustomer.getCity(), anotherCustomer.getCity());
    when(mockResultSet.getString("country"))
        .thenReturn(testCustomer.getCountry(), anotherCustomer.getCountry());
    when(mockResultSet.getTimestamp("registered_at"))
        .thenReturn(
            Timestamp.valueOf(testCustomer.getRegisteredAt()),
            Timestamp.valueOf(anotherCustomer.getRegisteredAt()));
    when(mockResultSet.getString("branch_code"))
        .thenReturn(testCustomer.getBranchCode(), anotherCustomer.getBranchCode());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<Customer> customers = customerDAO.searchByName("John");

    assertFalse(customers.isEmpty());
    assertEquals(2, customers.size());
    verify(mockPreparedStatement, times(1)).setString(1, "%john%");
    verify(mockPreparedStatement, times(1)).setString(2, "%john%");
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(3)).next();
    verify(mockConnection, times(1)).close();
  }
}
