package com.accuratebank.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.dao.UserDAO;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

  @Mock private UserDAO userDAO;

  private AuthenticationService authenticationService;

  private User testUser;
  private ArgumentCaptor<User> userCaptor;

  @BeforeEach
  void setUp() {
    authenticationService = new AuthenticationService(userDAO);
    userCaptor = ArgumentCaptor.forClass(User.class);
    testUser = new User();
    testUser.setUserId(1);
    testUser.setUsername("testuser");
    testUser.setPasswordHash(
        com.accuratebank.util.PasswordUtil.hashPassword("testpassword")); // Hashed password
    testUser.setRole(Role.TELLER);
    testUser.setActive(true);
    testUser.setCreatedAt(LocalDateTime.now());
  }

  @Test
  @DisplayName("Should authenticate user with correct credentials")
  void authenticate_success() throws SQLException {
    when(userDAO.findByUsername("testuser")).thenReturn(Optional.of(testUser));

    Optional<User> authenticatedUser =
        authenticationService.authenticate("testuser", "testpassword");

    assertTrue(authenticatedUser.isPresent());
    assertEquals("testuser", authenticatedUser.get().getUsername());
    verify(userDAO, times(1)).updateLastLogin(testUser.getUserId());
  }

  @Test
  @DisplayName("Should not authenticate user with incorrect password")
  void authenticate_incorrectPassword() throws SQLException {
    when(userDAO.findByUsername("testuser")).thenReturn(Optional.of(testUser));

    Optional<User> authenticatedUser =
        authenticationService.authenticate("testuser", "wrongpassword");

    assertFalse(authenticatedUser.isPresent());
    verify(userDAO, never()).updateLastLogin(anyInt());
  }

  @Test
  @DisplayName("Should not authenticate non-existent user")
  void authenticate_userNotFound() throws SQLException {
    when(userDAO.findByUsername("nonexistent")).thenReturn(Optional.empty());

    Optional<User> authenticatedUser =
        authenticationService.authenticate("nonexistent", "password");

    assertFalse(authenticatedUser.isPresent());
    verify(userDAO, never()).updateLastLogin(anyInt());
  }

  @Test
  @DisplayName("Should not authenticate inactive user")
  void authenticate_inactiveUser() throws SQLException {
    testUser.setActive(false);
    when(userDAO.findByUsername("testuser")).thenReturn(Optional.of(testUser));

    Optional<User> authenticatedUser =
        authenticationService.authenticate("testuser", "testpassword");

    assertFalse(authenticatedUser.isPresent());
    verify(userDAO, never()).updateLastLogin(anyInt());
  }

  @Test
  @DisplayName("Should handle SQLException during authentication")
  void authenticate_sqlException() throws SQLException {
    when(userDAO.findByUsername("testuser")).thenThrow(new SQLException("Database error"));

    Optional<User> authenticatedUser =
        authenticationService.authenticate("testuser", "testpassword");

    assertFalse(authenticatedUser.isPresent());
    verify(userDAO, never()).updateLastLogin(anyInt());
  }

  @Test
  @DisplayName("Should register a new user successfully")
  void registerUser_success() throws SQLException {
    User newUser =
        new User("newuser", "newpassword", Role.TELLER, "New User", "new@example.com", "BR001");
    when(userDAO.create(any(User.class))).thenReturn(newUser);

    authenticationService.registerUser(newUser);

    verify(userDAO, times(1)).create(userCaptor.capture());
    // Assert plain text
    assertEquals("newpassword", userCaptor.getValue().getPasswordHash());
    assertTrue(userCaptor.getValue().isActive()); // Should be active by default
  }

  @Test
  @DisplayName("Should create a new user successfully")
  void createUser_success() throws SQLException {
    User newUser =
        new User(
            "createuser",
            "createpassword",
            Role.ADMIN,
            "Create User",
            "create@example.com",
            "BR002");
    when(userDAO.create(any(User.class))).thenReturn(newUser);

    User createdUser = authenticationService.createUser(newUser);

    assertNotNull(createdUser);
    assertEquals("createuser", createdUser.getUsername());
    // Assert plain text
    assertEquals("createpassword", createdUser.getPasswordHash());
    assertTrue(createdUser.isActive());
    verify(userDAO, times(1)).create(newUser);
  }

  @Test
  @DisplayName("Should change password successfully with correct old password")
  void changePassword_success() throws SQLException {
    when(userDAO.findById(testUser.getUserId())).thenReturn(Optional.of(testUser));

    boolean success =
        authenticationService.changePassword(testUser.getUserId(), "testpassword", "newpassword");

    assertTrue(success);
    verify(userDAO, times(1)).update(userCaptor.capture());
    // Verify plain text
    assertEquals("newpassword", userCaptor.getValue().getPasswordHash());
  }

  @Test
  @DisplayName("Should not change password with incorrect old password")
  void changePassword_incorrectOldPassword() throws SQLException {
    when(userDAO.findById(testUser.getUserId())).thenReturn(Optional.of(testUser));

    boolean success =
        authenticationService.changePassword(
            testUser.getUserId(), "wrongoldpassword", "newpassword");

    assertFalse(success);
    // Should remain unchanged (still verifies against "testpassword")
    assertTrue(
        com.accuratebank.util.PasswordUtil.verifyPassword(
            "testpassword", testUser.getPasswordHash()));
    verify(userDAO, never()).update(any(User.class));
  }

  @Test
  @DisplayName("Should not change password for non-existent user")
  void changePassword_userNotFound() throws SQLException {
    when(userDAO.findById(anyInt())).thenReturn(Optional.empty());

    boolean success = authenticationService.changePassword(100, "oldpassword", "newpassword");

    assertFalse(success);
    verify(userDAO, never()).update(any(User.class));
  }

  @Test
  @DisplayName("Should handle SQLException during change password")
  void changePassword_sqlException() throws SQLException {
    when(userDAO.findById(testUser.getUserId())).thenReturn(Optional.of(testUser));
    doThrow(new SQLException("Update error")).when(userDAO).update(any(User.class));

    boolean success =
        authenticationService.changePassword(testUser.getUserId(), "testpassword", "newpassword");

    assertFalse(success);
    verify(userDAO, times(1)).update(userCaptor.capture());
    assertNotEquals(
        "newpassword", userCaptor.getValue().getPasswordHash()); // Assert on the captured user
    assertTrue(userCaptor.getValue().getPasswordHash().startsWith("$2a$"));
  }
}
