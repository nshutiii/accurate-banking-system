package com.accuratebank.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.accuratebank.dao.CustomerDAO;
import com.accuratebank.model.Customer;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CustomerServiceTest {

  @Mock private CustomerDAO customerDAO;

  private CustomerService customerService;

  private User currentUserAdmin;
  private User currentUserTeller;
  private User currentUserManager;
  private Customer testCustomer;
  private LocalDateTime testTime;

  @BeforeEach
  void setUp() {
    currentUserAdmin =
        new User("admin", "pass", Role.ADMIN, "Admin User", "admin@bank.com", "BR001");
    currentUserAdmin.setUserId(1);
    currentUserAdmin.setCreatedAt(LocalDateTime.now());
    currentUserAdmin.setLastLogin(LocalDateTime.now());
    currentUserAdmin.setActive(true);

    currentUserTeller =
        new User("teller", "pass", Role.TELLER, "Teller User", "teller@bank.com", "BR001");
    currentUserTeller.setUserId(2);
    currentUserTeller.setCreatedAt(LocalDateTime.now());
    currentUserTeller.setLastLogin(LocalDateTime.now());
    currentUserTeller.setActive(true);

    currentUserManager =
        new User("manager", "pass", Role.MANAGER, "Manager User", "manager@bank.com", "BR001");
    currentUserManager.setUserId(3);
    currentUserManager.setCreatedAt(LocalDateTime.now());
    currentUserManager.setLastLogin(LocalDateTime.now());
    currentUserManager.setActive(true);

    customerService = new CustomerService(customerDAO, currentUserAdmin);

    testTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

    testCustomer = new Customer();
    testCustomer.setCustomerId(101);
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

  // --- createCustomer Tests ---
  @Test
  @DisplayName("Admin should create a new customer successfully")
  void createCustomer_admin_success() throws SQLException {
    Customer customerToCreate =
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
    when(customerDAO.create(any(Customer.class))).thenReturn(customerToCreate);

    Customer createdCustomer = customerService.createCustomer(customerToCreate);

    assertNotNull(createdCustomer);
    assertEquals("Jane", createdCustomer.getFirstName());
    verify(customerDAO, times(1)).create(any(Customer.class));
  }

  @Test
  @DisplayName("Teller should not create a new customer due to permission")
  void createCustomer_teller_permissionDenied() throws SQLException {
    customerService = new CustomerService(customerDAO, currentUserTeller); // Switch to Teller user

    Customer customerToCreate =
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

    SecurityException thrown =
        assertThrows(
            SecurityException.class,
            () -> {
              customerService.createCustomer(customerToCreate);
            });
    assertEquals("User does not have permission to create customers.", thrown.getMessage());
    verify(customerDAO, never()).create(any(Customer.class));
  }

  // --- getCustomerById Tests ---
  @Test
  @DisplayName("Should get customer by ID successfully")
  void getCustomerById_success() throws SQLException {
    when(customerDAO.findById(anyInt())).thenReturn(Optional.of(testCustomer));

    Optional<Customer> foundCustomer =
        customerService.getCustomerById(testCustomer.getCustomerId());

    assertTrue(foundCustomer.isPresent());
    assertEquals(testCustomer.getCustomerId(), foundCustomer.get().getCustomerId());
    verify(customerDAO, times(1)).findById(testCustomer.getCustomerId());
  }

  @Test
  @DisplayName("Should return empty optional if customer not found by ID")
  void getCustomerById_notFound() throws SQLException {
    when(customerDAO.findById(anyInt())).thenReturn(Optional.empty());

    Optional<Customer> foundCustomer = customerService.getCustomerById(999);

    assertFalse(foundCustomer.isPresent());
    verify(customerDAO, times(1)).findById(999);
  }

  // --- getCustomerByNationalId Tests ---
  @Test
  @DisplayName("Should get customer by National ID successfully")
  void getCustomerByNationalId_success() throws SQLException {
    when(customerDAO.findByNationalId(anyString())).thenReturn(Optional.of(testCustomer));

    Optional<Customer> foundCustomer =
        customerService.getCustomerByNationalId(testCustomer.getNationalId());

    assertTrue(foundCustomer.isPresent());
    assertEquals(testCustomer.getNationalId(), foundCustomer.get().getNationalId());
    verify(customerDAO, times(1)).findByNationalId(testCustomer.getNationalId());
  }

  @Test
  @DisplayName("Should return empty optional if customer not found by National ID")
  void getCustomerByNationalId_notFound() throws SQLException {
    when(customerDAO.findByNationalId(anyString())).thenReturn(Optional.empty());

    Optional<Customer> foundCustomer = customerService.getCustomerByNationalId("NONEXISTENT");

    assertFalse(foundCustomer.isPresent());
    verify(customerDAO, times(1)).findByNationalId("NONEXISTENT");
  }

  // --- updateCustomer Tests ---
  @Test
  @DisplayName("Admin should update customer successfully")
  void updateCustomer_admin_success() throws SQLException {
    testCustomer.setFirstName("Jane");
    testCustomer.setEmail("jane.doe@example.com");

    customerService.updateCustomer(testCustomer);

    verify(customerDAO, times(1)).update(testCustomer);
  }

  @Test
  @DisplayName("Teller should not update customer due to permission")
  void updateCustomer_teller_permissionDenied() throws SQLException {
    customerService = new CustomerService(customerDAO, currentUserTeller); // Switch to Teller user
    testCustomer.setFirstName("Jane");

    SecurityException thrown =
        assertThrows(
            SecurityException.class,
            () -> {
              customerService.updateCustomer(testCustomer);
            });
    assertEquals("User does not have permission to update customers.", thrown.getMessage());
    verify(customerDAO, never()).update(any(Customer.class));
  }

  // --- deleteCustomer Tests ---
  @Test
  @DisplayName("Admin should delete customer successfully")
  void deleteCustomer_admin_success() throws SQLException {
    doNothing().when(customerDAO).delete(anyInt());

    customerService.deleteCustomer(testCustomer.getCustomerId());

    verify(customerDAO, times(1)).delete(testCustomer.getCustomerId());
  }

  @Test
  @DisplayName("Teller should not delete customer due to permission") // Changed from Manager
  void deleteCustomer_teller_permissionDenied() throws SQLException {
    customerService = new CustomerService(customerDAO, currentUserTeller); // Switch to Teller user

    SecurityException thrown =
        assertThrows(
            SecurityException.class,
            () -> {
              customerService.deleteCustomer(testCustomer.getCustomerId());
            });
    assertEquals("User does not have permission to delete customers.", thrown.getMessage());
    verify(customerDAO, never()).delete(anyInt());
  }

  // --- searchCustomers Tests ---
  @Test
  @DisplayName("Admin should search customers by name successfully")
  void searchCustomers_admin_success() throws SQLException {
    when(customerDAO.searchByName(anyString())).thenReturn(List.of(testCustomer));

    List<Customer> customers = customerService.searchCustomers("John");

    assertFalse(customers.isEmpty());
    assertEquals(1, customers.size());
    verify(customerDAO, times(1)).searchByName("John");
  }

  @Test
  @DisplayName("Teller should not search customers by name due to permission")
  void searchCustomers_teller_permissionDenied() throws SQLException {
    customerService = new CustomerService(customerDAO, currentUserTeller); // Switch to Teller user

    SecurityException thrown =
        assertThrows(
            SecurityException.class,
            () -> {
              customerService.searchCustomers("John");
            });
    assertEquals("User does not have permission to search customers.", thrown.getMessage());
    verify(customerDAO, never()).searchByName(anyString());
  }
}
