package com.accuratebank.util;

import com.accuratebank.controller.AccountService;
import com.accuratebank.dao.*;
import com.accuratebank.model.Account;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import java.math.BigDecimal;

public class ManualAccountCreationTest {

  public static void main(String[] args) {
    System.out.println("Starting Manual Account Creation Test...");

    try {
      // 1. Setup Dependencies
      AccountDAO accountDAO = new AccountDAOImpl();
      CustomerDAO customerDAO = new CustomerDAOImpl();
      TransactionDAO transactionDAO = new TransactionDAOImpl();

      // Mock Admin User
      User adminUser = new User();
      adminUser.setUserId(1); // Assuming ID 1 exists
      adminUser.setUsername("admin");
      adminUser.setRole(Role.ADMIN);

      AccountService accountService =
          new AccountService(accountDAO, customerDAO, transactionDAO, adminUser);

      // 2. Attempt Creation
      System.out.println("Attempting to create account...");
      // Assuming Customer ID 1 exists (from seed data)
      Integer customerId = 1;
      String accountType = "SAVINGS";
      BigDecimal initialDeposit = BigDecimal.valueOf(5000);
      String branchCode = "HQ01";
      BigDecimal interestRate = BigDecimal.valueOf(0.05);

      Account createdAccount =
          accountService.createAccount(
              customerId, accountType, initialDeposit, branchCode, interestRate);

      if (createdAccount != null && createdAccount.getAccountId() != null) {
        System.out.println("SUCCESS: Account created with ID: " + createdAccount.getAccountId());
        System.out.println("Account Number: " + createdAccount.getAccountNumber());
        System.out.println("Balance: " + createdAccount.getBalance());
      } else {
        System.err.println("FAILURE: Account creation returned null or invalid ID.");
      }

    } catch (Exception e) {
      System.err.println("EXCEPTION: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
