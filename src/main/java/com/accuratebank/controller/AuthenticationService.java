package com.accuratebank.controller;

import com.accuratebank.dao.UserDAO;
import com.accuratebank.model.User;
import java.sql.SQLException;
import java.util.Optional;

/** Service for handling user authentication */
public class AuthenticationService {

  private final UserDAO userDAO;

  public AuthenticationService(UserDAO userDAO) {
    this.userDAO = userDAO;
  }

  /**
   * Authenticate a user with username and password
   *
   * @param username Username
   * @param password Plain text password
   * @return Optional containing the User if authentication successful
   */
  public Optional<User> authenticate(String username, String password) {
    try {
      Optional<User> userOpt = userDAO.findByUsername(username);

      if (userOpt.isPresent()) {
        User user = userOpt.get();

        // Check if user is active
        if (!user.isActive()) {
          return Optional.empty();
        }

        // Verify password (Plain text per user request)
        if (password.equals(user.getPasswordHash())) {
          // Update last login
          userDAO.updateLastLogin(user.getUserId());
          return Optional.of(user);
        }
      }

      return Optional.empty();
    } catch (SQLException e) {
      System.err.println("Authentication error: " + e.getMessage());
      return Optional.empty();
    }
  }

  public void registerUser(User user) throws SQLException {
    // Plain text password per user request
    userDAO.create(user);
  }

  /**
   * Create a new user with plain text password
   *
   * @param user User object
   * @return Created user
   */
  public User createUser(User user) throws SQLException {
    // Plain text password per user request
    return userDAO.create(user);
  }

  /**
   * Change user password
   *
   * @param userId User ID
   * @param oldPassword Old password (plain text)
   * @param newPassword New password (plain text)
   * @return true if password changed successfully
   */
  public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
    try {
      Optional<User> userOpt = userDAO.findById(userId);

      if (userOpt.isPresent()) {
        User user = userOpt.get();

        // Verify old password (Plain text)
        if (oldPassword.equals(user.getPasswordHash())) {
          // Set new password (Plain text)
          user.setPasswordHash(newPassword);
          userDAO.update(user);
          return true;
        }
      }

      return false;
    } catch (SQLException e) {
      System.err.println("Error changing password: " + e.getMessage());
      return false;
    }
  }
}
