package com.accuratebank.dao;

import com.accuratebank.model.Customer;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Data Access Object interface for Customer operations */
public interface CustomerDAO {

  /** Create a new customer */
  Customer create(Customer customer) throws SQLException;

  /** Find customer by ID */
  Optional<Customer> findById(Integer customerId) throws SQLException;

  /** Find customer by national ID */
  Optional<Customer> findByNationalId(String nationalId) throws SQLException;

  /** Update existing customer */
  void update(Customer customer) throws SQLException;

  /** Delete customer by ID */
  void delete(Integer customerId) throws SQLException;

  /** Get all customers */
  List<Customer> findAll() throws SQLException;

  /** Find customers by branch */
  List<Customer> findByBranch(String branchCode) throws SQLException;

  /** Search customers by name */
  List<Customer> searchByName(String searchTerm) throws SQLException;
}
