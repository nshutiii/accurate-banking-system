package com.accuratebank.dao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import com.accuratebank.util.DatabaseConnection;
import java.sql.*;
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
@MockitoSettings(
    strictness =
        Strictness.LENIENT) // Temporarily set lenient to bypass UnnecessaryStubbingException
class UserDAOImplTest {

  @Mock private static Connection mockConnection;
  @Mock private static PreparedStatement mockPreparedStatement;
  @Mock private static ResultSet mockResultSet;
  @Mock private static Statement mockStatement; // For findAll

  private UserDAOImpl userDAO;

  private User testUser;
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
    userDAO = new UserDAOImpl(); // Instantiate the real class

    testTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

    // Mock the static getConnection method for each test
    when(mockDatabaseConnectionInstance.getConnection()).thenReturn(mockConnection);
    mockedDatabaseConnection
        .when(DatabaseConnection::getInstance)
        .thenReturn(mockDatabaseConnectionInstance);

    testUser = new User();
    testUser.setUserId(1);
    testUser.setUsername("testuser");
    testUser.setPasswordHash("hashedpassword"); // Plaintext
    testUser.setRole(Role.TELLER);
    testUser.setFullName("Test User");
    testUser.setEmail("test@example.com");
    testUser.setBranchCode("BR001");
    testUser.setActive(true);
    testUser.setCreatedAt(testTime);
    testUser.setLastLogin(testTime);
  }

  @Test
  @DisplayName("Should find user by username successfully")
  void findByUsername_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("user_id")).thenReturn(testUser.getUserId());
    when(mockResultSet.getString("username")).thenReturn(testUser.getUsername());
    when(mockResultSet.getString("password_hash")).thenReturn(testUser.getPasswordHash());
    when(mockResultSet.getString("role")).thenReturn(testUser.getRole().name());
    when(mockResultSet.getString("full_name")).thenReturn(testUser.getFullName());
    when(mockResultSet.getString("email")).thenReturn(testUser.getEmail());
    when(mockResultSet.getString("branch_code")).thenReturn(testUser.getBranchCode());
    when(mockResultSet.getTimestamp("created_at"))
        .thenReturn(Timestamp.valueOf(testUser.getCreatedAt()));
    when(mockResultSet.getTimestamp("last_login"))
        .thenReturn(Timestamp.valueOf(testUser.getLastLogin()));
    when(mockResultSet.getBoolean("is_active")).thenReturn(testUser.isActive());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<User> foundUser = userDAO.findByUsername(testUser.getUsername());

    assertTrue(foundUser.isPresent());
    assertEquals(testUser.getUsername(), foundUser.get().getUsername());
    verify(mockPreparedStatement, times(1)).setString(1, testUser.getUsername());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next(); // Called once to get the row
    verify(mockConnection, times(1)).close(); // Ensure connection is closed
  }

  @Test
  @DisplayName("Should return empty optional if user not found by username")
  void findByUsername_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<User> foundUser = userDAO.findByUsername("nonexistent");

    assertFalse(foundUser.isPresent());
    verify(mockPreparedStatement, times(1)).setString(1, "nonexistent");
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close(); // Ensure connection is closed
  }

  @Test
  @DisplayName("Should find user by ID successfully")
  void findById_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("user_id")).thenReturn(testUser.getUserId());
    when(mockResultSet.getString("username")).thenReturn(testUser.getUsername());
    when(mockResultSet.getString("password_hash")).thenReturn(testUser.getPasswordHash());
    when(mockResultSet.getString("role")).thenReturn(testUser.getRole().name());
    when(mockResultSet.getString("full_name")).thenReturn(testUser.getFullName());
    when(mockResultSet.getString("email")).thenReturn(testUser.getEmail());
    when(mockResultSet.getString("branch_code")).thenReturn(testUser.getBranchCode());
    when(mockResultSet.getTimestamp("created_at"))
        .thenReturn(Timestamp.valueOf(testUser.getCreatedAt()));
    when(mockResultSet.getTimestamp("last_login"))
        .thenReturn(Timestamp.valueOf(testUser.getLastLogin()));
    when(mockResultSet.getBoolean("is_active")).thenReturn(testUser.isActive());
    when(mockResultSet.wasNull()).thenReturn(false);

    Optional<User> foundUser = userDAO.findById(testUser.getUserId());

    assertTrue(foundUser.isPresent());
    assertEquals(testUser.getUserId(), foundUser.get().getUserId());
    verify(mockPreparedStatement, times(1)).setInt(1, testUser.getUserId());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should return empty optional if user not found by ID")
  void findById_notFound() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    when(mockResultSet.next()).thenReturn(false);

    Optional<User> foundUser = userDAO.findById(999);

    assertFalse(foundUser.isPresent());
    verify(mockPreparedStatement, times(1)).setInt(1, 999);
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should create a new user successfully")
  void create_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery())
        .thenReturn(mockResultSet); // For the RETURNING clause
    // Mock for RETURNING clause
    when(mockResultSet.next()).thenReturn(true);
    when(mockResultSet.getInt("user_id")).thenReturn(2);
    when(mockResultSet.getTimestamp("created_at"))
        .thenReturn(Timestamp.valueOf(testTime.plusHours(1)));
    when(mockResultSet.wasNull()).thenReturn(false);

    User newUser =
        new User("newuser", "newpassword", Role.ADMIN, "New User", "new@example.com", "BR002");
    User createdUser = userDAO.create(newUser);

    assertNotNull(createdUser.getUserId());
    assertEquals(2, createdUser.getUserId());
    assertEquals(testTime.plusHours(1), createdUser.getCreatedAt());

    verify(mockPreparedStatement, times(1)).setString(1, newUser.getUsername());
    verify(mockPreparedStatement, times(1)).setString(2, newUser.getPasswordHash());
    verify(mockPreparedStatement, times(1)).setString(3, newUser.getRole().name());
    verify(mockPreparedStatement, times(1)).setString(4, newUser.getFullName());
    verify(mockPreparedStatement, times(1)).setString(5, newUser.getEmail());
    verify(mockPreparedStatement, times(1)).setString(6, newUser.getBranchCode());
    verify(mockPreparedStatement, times(1)).setBoolean(7, newUser.isActive());
    verify(mockPreparedStatement, times(1)).executeQuery(); // executeQuery for RETURNING
    verify(mockResultSet, times(1)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should update an existing user successfully")
  void update_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);
    testUser.setFullName("Updated Name");
    testUser.setEmail("updated@example.com");

    userDAO.update(testUser);

    verify(mockPreparedStatement, times(1)).setString(1, testUser.getUsername());
    verify(mockPreparedStatement, times(1)).setString(2, testUser.getPasswordHash());
    verify(mockPreparedStatement, times(1)).setString(3, testUser.getRole().name());
    verify(mockPreparedStatement, times(1)).setString(4, testUser.getFullName());
    verify(mockPreparedStatement, times(1)).setString(5, testUser.getEmail());
    verify(mockPreparedStatement, times(1)).setString(6, testUser.getBranchCode());
    verify(mockPreparedStatement, times(1)).setBoolean(7, testUser.isActive());
    verify(mockPreparedStatement, times(1)).setInt(8, testUser.getUserId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should delete a user successfully")
  void delete_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);
    userDAO.delete(testUser.getUserId());

    verify(mockPreparedStatement, times(1)).setInt(1, testUser.getUserId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find all users successfully")
  void findAll_success() throws SQLException {
    when(mockConnection.createStatement()).thenReturn(mockStatement);
    when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

    // Mock for a single user for simplicity for now
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);

    when(mockResultSet.getInt("user_id")).thenReturn(testUser.getUserId());
    when(mockResultSet.getString("username")).thenReturn(testUser.getUsername());
    when(mockResultSet.getString("password_hash")).thenReturn(testUser.getPasswordHash());
    when(mockResultSet.getString("role")).thenReturn(testUser.getRole().name());
    when(mockResultSet.getString("full_name")).thenReturn(testUser.getFullName());
    when(mockResultSet.getString("email")).thenReturn(testUser.getEmail());
    when(mockResultSet.getString("branch_code")).thenReturn(testUser.getBranchCode());
    when(mockResultSet.getTimestamp("created_at"))
        .thenReturn(Timestamp.valueOf(testUser.getCreatedAt()));
    when(mockResultSet.getTimestamp("last_login"))
        .thenReturn(Timestamp.valueOf(testUser.getLastLogin()));
    when(mockResultSet.getBoolean("is_active")).thenReturn(testUser.isActive());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<User> users = userDAO.findAll();

    assertFalse(users.isEmpty());
    assertEquals(1, users.size()); // Expecting one user for now
    assertEquals(testUser.getUsername(), users.get(0).getUsername()); // Basic assertion
    verify(mockStatement, times(1)).executeQuery(anyString());
    verify(mockResultSet, times(2)).next(); // 1 for data, 1 for false
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should find users by branch successfully")
  void findByBranch_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
    // Setup for single user
    when(mockResultSet.next()).thenReturn(true).thenReturn(false);
    when(mockResultSet.getInt("user_id")).thenReturn(testUser.getUserId());
    when(mockResultSet.getString("username")).thenReturn(testUser.getUsername());
    when(mockResultSet.getString("password_hash")).thenReturn(testUser.getPasswordHash());
    when(mockResultSet.getString("role")).thenReturn(testUser.getRole().name());
    when(mockResultSet.getString("full_name")).thenReturn(testUser.getFullName());
    when(mockResultSet.getString("email")).thenReturn(testUser.getEmail());
    when(mockResultSet.getString("branch_code")).thenReturn(testUser.getBranchCode());
    when(mockResultSet.getTimestamp("created_at"))
        .thenReturn(Timestamp.valueOf(testUser.getCreatedAt()));
    when(mockResultSet.getTimestamp("last_login"))
        .thenReturn(Timestamp.valueOf(testUser.getLastLogin()));
    when(mockResultSet.getBoolean("is_active")).thenReturn(testUser.isActive());
    when(mockResultSet.wasNull()).thenReturn(false);

    List<User> users = userDAO.findByBranch(testUser.getBranchCode());

    assertFalse(users.isEmpty());
    assertEquals(1, users.size());
    assertEquals(testUser.getBranchCode(), users.get(0).getBranchCode());
    verify(mockPreparedStatement, times(1)).setString(1, testUser.getBranchCode());
    verify(mockPreparedStatement, times(1)).executeQuery();
    verify(mockResultSet, times(2)).next();
    verify(mockConnection, times(1)).close();
  }

  @Test
  @DisplayName("Should update last login successfully")
  void updateLastLogin_success() throws SQLException {
    when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
    when(mockPreparedStatement.executeUpdate()).thenReturn(1);

    userDAO.updateLastLogin(testUser.getUserId());

    verify(mockPreparedStatement, times(1)).setInt(1, testUser.getUserId());
    verify(mockPreparedStatement, times(1)).executeUpdate();
    verify(mockConnection, times(1)).close();
  }
}
