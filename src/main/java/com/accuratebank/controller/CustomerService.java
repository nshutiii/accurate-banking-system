package com.accuratebank.controller;

import com.accuratebank.dao.CustomerDAO;
import com.accuratebank.model.Customer;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Service for customer management operations */
public class CustomerService {

  private final CustomerDAO customerDAO;
  private final User currentUser;

  public CustomerService(CustomerDAO customerDAO, User currentUser) {
    // In a real application, dependency injection would be a better approach
    this.customerDAO = customerDAO;
    this.currentUser = currentUser;
  }

  /** Create a new customer */
  public Customer createCustomer(Customer customer) throws SQLException {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      throw new SecurityException("User does not have permission to create customers.");
    }
    return customerDAO.create(customer);
  }

  /** Get customer by ID */
  public Optional<Customer> getCustomerById(Integer customerId) {
    try {
      return customerDAO.findById(customerId);
    } catch (SQLException e) {
      System.err.println("Error fetching customer: " + e.getMessage());
      return Optional.empty();
    }
  }

  /** Get customer by national ID */
  public Optional<Customer> getCustomerByNationalId(String nationalId) {
    try {
      return customerDAO.findByNationalId(nationalId);
    } catch (SQLException e) {
      System.err.println("Error fetching customer: " + e.getMessage());
      return Optional.empty();
    }
  }

  /** Update customer */
  public void updateCustomer(Customer customer) throws SQLException {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      throw new SecurityException("User does not have permission to update customers.");
    }
    customerDAO.update(customer);
  }

  /** Delete customer by ID */
  public void deleteCustomer(Integer customerId) throws SQLException {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      throw new SecurityException("User does not have permission to delete customers.");
    }
    customerDAO.delete(customerId);
  }

  /** Get all customers */
  public List<Customer> getAllCustomers() {
    try {
      return customerDAO.findAll();
    } catch (SQLException e) {
      System.err.println("Error fetching customers: " + e.getMessage());
      return List.of();
    }
  }

  /** Search customers by name */
  public List<Customer> searchCustomers(String searchTerm) {
    if (!hasPermission(Role.ADMIN, Role.MANAGER)) {
      throw new SecurityException("User does not have permission to search customers.");
    }
    try {
      return customerDAO.searchByName(searchTerm);
    } catch (SQLException e) {
      System.err.println("Error searching customers: " + e.getMessage());
      return List.of();
    }
  }

  /** Helper method to check if the current user has one of the allowed roles. */
  private boolean hasPermission(Role... allowedRoles) {
    if (currentUser == null || currentUser.getRole() == null) {
      return false;
    }
    for (Role role : allowedRoles) {
      if (currentUser.getRole() == role) {
        return true;
      }
    }
    return false;
  }
}
