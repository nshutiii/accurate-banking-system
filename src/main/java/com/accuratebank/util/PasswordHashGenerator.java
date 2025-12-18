package com.accuratebank.util;

/**
 * Utility class to generate plaintext passwords Run this to generate passwords for the default
 * users
 */
public class PasswordHashGenerator {

  public static void main(String[] args) {
    // Passwords for default users
    String adminPassword = "admin123";
    String tellerPassword = "teller123";
    String managerPassword = "manager123";

    System.out.println("=== Plaintext Passwords ===");
    System.out.println();
    System.out.println("Admin (admin123):");
    System.out.println(adminPassword);
    System.out.println();
    System.out.println("Teller (teller123):");
    System.out.println(tellerPassword);
    System.out.println();
    System.out.println("Manager (manager123):");
    System.out.println(managerPassword);
    System.out.println();
    System.out.println("=== SQL UPDATE Statements ===");
    System.out.println();
    System.out.println(
        "UPDATE users SET password_hash = '" + adminPassword + "' WHERE username = 'admin';");
    System.out.println(
        "UPDATE users SET password_hash = '" + tellerPassword + "' WHERE username = 'teller1';");
    System.out.println(
        "UPDATE users SET password_hash = '" + managerPassword + "' WHERE username = 'manager1';");
  }
}
