package com.accuratebank.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

  /**
   * Hashes a plaintext password using BCrypt.
   *
   * @param plaintextPassword The password to hash.
   * @return The BCrypt hashed password.
   */
  public static String hashPassword(String plaintextPassword) {
    return BCrypt.hashpw(plaintextPassword, BCrypt.gensalt());
  }

  /**
   * Verifies a plaintext password against a BCrypt hashed password.
   *
   * @param plaintextPassword The plaintext password to check.
   * @param hashedPassword The BCrypt hashed password to compare against.
   * @return true if the plaintext password matches the hashed password, false otherwise.
   */
  public static boolean verifyPassword(String plaintextPassword, String hashedPassword) {
    try {
      return BCrypt.checkpw(plaintextPassword, hashedPassword);
    } catch (IllegalArgumentException | NullPointerException e) {
      System.err.println("Password verification failed: " + e.getMessage());
      return false;
    }
  }
}
