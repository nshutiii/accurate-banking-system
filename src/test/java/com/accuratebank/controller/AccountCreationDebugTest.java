package com.accuratebank.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.dao.AccountDAO;
import com.accuratebank.dao.CustomerDAO;
import com.accuratebank.dao.TransactionDAO;
import com.accuratebank.model.Account;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import java.math.BigDecimal;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountCreationDebugTest {

  @Mock private AccountDAO accountDAO;
  @Mock private CustomerDAO customerDAO;
  @Mock private TransactionDAO transactionDAO;
  @Mock private User currentUser;

  private AccountService accountService;

  @BeforeEach
  void setUp() {
    accountService = new AccountService(accountDAO, customerDAO, transactionDAO, currentUser);
  }

  @Test
  void createAccount_success_admin() throws SQLException {
    when(currentUser.getRole()).thenReturn(Role.ADMIN);
    when(accountDAO.create(any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

    Account created =
        accountService.createAccount(
            1, "SAVINGS", BigDecimal.valueOf(1000), "001", BigDecimal.ZERO);

    assertNotNull(created);
    assertEquals("SAVINGS", created.getAccountType().name());
    assertEquals(BigDecimal.valueOf(1000), created.getBalance());
  }

  @Test
  void createAccount_failure_permissionDenied() {
    when(currentUser.getRole()).thenReturn(Role.CUSTOMER);

    assertThrows(
        SecurityException.class,
        () ->
            accountService.createAccount(
                1, "SAVINGS", BigDecimal.valueOf(1000), "001", BigDecimal.ZERO));
  }
}
