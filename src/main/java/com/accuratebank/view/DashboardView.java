package com.accuratebank.view;

import com.accuratebank.controller.*;
import com.accuratebank.dao.AccountDAOImpl;
import com.accuratebank.dao.CustomerDAOImpl;
import com.accuratebank.dao.TransactionDAOImpl;
import com.accuratebank.model.*;
import com.accuratebank.model.enums.Role;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Main dashboard for the banking system */
public class DashboardView extends JFrame {

  private final User currentUser;
  private final TransactionService transactionService;
  private final AccountService accountService;
  private final CustomerService customerService;

  private JPanel mainPanel;
  private JTable accountTable;
  private DefaultTableModel accountTableModel;

  private JTable customerTable; // Added for Customer Management
  private DefaultTableModel customerTableModel; // Added for Customer Management

  public DashboardView(User user) {
    System.out.println("DashboardView: Constructor called for user: " + user.getUsername());
    this.currentUser = user;

    // Instantiate DAOs
    AccountDAOImpl accountDAO = new AccountDAOImpl();
    CustomerDAOImpl customerDAO = new CustomerDAOImpl();
    TransactionDAOImpl transactionDAO = new TransactionDAOImpl();

    // Instantiate Services with DAOs and currentUser
    this.transactionService = new TransactionService(accountDAO, transactionDAO, currentUser);
    this.accountService = new AccountService(accountDAO, customerDAO, transactionDAO, currentUser);
    this.customerService = new CustomerService(customerDAO, currentUser);

    initComponents();
    try {
      System.out.println("DashboardView: Calling loadAccounts().");
      loadAccounts();
    } catch (Exception e) {
      System.err.println("DashboardView: Error loading accounts: " + e.getMessage());
      e.printStackTrace();
    }
    System.out.println("DashboardView: Initialization complete.");
  }

  private void initComponents() {
    System.out.println("DashboardView: initComponents called.");
    setTitle("Accurate Banking System - Dashboard");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1200, 700);
    setLocationRelativeTo(null);

    // Main layout
    mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Header panel
    JPanel headerPanel = createHeaderPanel();
    mainPanel.add(headerPanel, BorderLayout.NORTH);

    // Center panel with tabs
    JTabbedPane tabbedPane = new JTabbedPane();
    tabbedPane.addTab("Accounts", createAccountsPanel());
    tabbedPane.addTab("Transactions", createTransactionsPanel());

    if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER) {
      tabbedPane.addTab("Loans", createLoansPanel());
      tabbedPane.addTab("Customers", createCustomersPanel());
    }

    mainPanel.add(tabbedPane, BorderLayout.CENTER);

    add(mainPanel);
  }

  private JPanel createHeaderPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(BorderFactory.createEtchedBorder());
    panel.setPreferredSize(new Dimension(0, 60));

    // Left side - Welcome message
    JLabel welcomeLabel =
        new JLabel("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
    welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
    welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
    panel.add(welcomeLabel, BorderLayout.WEST);

    // Right side - Logout button
    JButton logoutBtn = new JButton("Logout");
    logoutBtn.addActionListener(e -> logout());
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    btnPanel.add(logoutBtn);
    panel.add(btnPanel, BorderLayout.EAST);

    return panel;
  }

  private JPanel createAccountsPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Table
    String[] columns = {
      "Account ID", "Account Number", "Customer ID", "Type", "Balance", "Status", "Branch"
    };
    accountTableModel =
        new DefaultTableModel(columns, 0) {
          @Override
          public boolean isCellEditable(int row, int column) {
            return false;
          }
        };
    accountTable = new JTable(accountTableModel);
    JScrollPane scrollPane = new JScrollPane(accountTable);
    panel.add(scrollPane, BorderLayout.CENTER);

    // Button panel
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton refreshBtn = new JButton("Refresh");
    JButton viewDetailsBtn = new JButton("View Details");

    refreshBtn.addActionListener(e -> loadAccounts());
    viewDetailsBtn.addActionListener(e -> viewAccountDetails());

    btnPanel.add(refreshBtn);
    btnPanel.add(viewDetailsBtn);

    // Add Create Account button for ADMIN and MANAGER
    if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.MANAGER) {
      JButton createAccountBtn = new JButton("Create Account");
      createAccountBtn.addActionListener(e -> createAccountForCustomer());
      btnPanel.add(createAccountBtn);
    }
    panel.add(btnPanel, BorderLayout.SOUTH);

    return panel;
  }

  private JPanel createTransactionsPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Form panel
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBorder(BorderFactory.createTitledBorder("Transaction Operations"));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Account ID
    gbc.gridx = 0;
    gbc.gridy = 0;
    formPanel.add(new JLabel("Account ID:"), gbc);
    gbc.gridx = 1;
    JTextField accountIdField = new JTextField(15);
    formPanel.add(accountIdField, gbc);

    // Amount
    gbc.gridx = 0;
    gbc.gridy = 1;
    formPanel.add(new JLabel("Amount:"), gbc);
    gbc.gridx = 1;
    JTextField amountField = new JTextField(15);
    formPanel.add(amountField, gbc);

    // Description
    gbc.gridx = 0;
    gbc.gridy = 2;
    formPanel.add(new JLabel("Description:"), gbc);
    gbc.gridx = 1;
    JTextField descField = new JTextField(15);
    formPanel.add(descField, gbc);

    // Buttons
    gbc.gridx = 0;
    gbc.gridy = 3;
    gbc.gridwidth = 2;
    JPanel txnBtnPanel = new JPanel(new FlowLayout());
    JButton depositBtn = new JButton("Deposit");
    JButton withdrawBtn = new JButton("Withdraw");
    JButton transferBtn = new JButton("Transfer");

    depositBtn.addActionListener(e -> performDeposit(accountIdField, amountField, descField));
    withdrawBtn.addActionListener(e -> performWithdrawal(accountIdField, amountField, descField));
    transferBtn.addActionListener(e -> performTransfer(accountIdField, amountField, descField));

    txnBtnPanel.add(depositBtn);
    txnBtnPanel.add(withdrawBtn);
    txnBtnPanel.add(transferBtn);
    formPanel.add(txnBtnPanel, gbc);

    panel.add(formPanel, BorderLayout.NORTH);

    // Transaction history button
    JPanel historyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton viewHistoryBtn = new JButton("View Transaction History");
    viewHistoryBtn.addActionListener(e -> viewTransactionHistory(accountIdField));
    historyPanel.add(viewHistoryBtn);
    panel.add(historyPanel, BorderLayout.CENTER);

    return panel;
  }

  private JPanel createLoansPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Form panel
    JPanel formPanel = new JPanel(new GridBagLayout());
    formPanel.setBorder(BorderFactory.createTitledBorder("Loan Operations"));
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Customer ID
    gbc.gridx = 0;
    gbc.gridy = 0;
    formPanel.add(new JLabel("Customer ID:"), gbc);
    gbc.gridx = 1;
    JTextField customerIdField = new JTextField(15);
    formPanel.add(customerIdField, gbc);

    // Loan Amount
    gbc.gridx = 0;
    gbc.gridy = 1;
    formPanel.add(new JLabel("Loan Amount:"), gbc);
    gbc.gridx = 1;
    JTextField loanAmountField = new JTextField(15);
    formPanel.add(loanAmountField, gbc);

    // Interest Rate
    gbc.gridx = 0;
    gbc.gridy = 2;
    formPanel.add(new JLabel("Interest Rate (%):"), gbc);
    gbc.gridx = 1;
    JTextField interestRateField = new JTextField(15);
    interestRateField.setText("5.0");
    formPanel.add(interestRateField, gbc);

    // Buttons
    gbc.gridx = 0;
    gbc.gridy = 3;
    gbc.gridwidth = 2;
    JPanel loanBtnPanel = new JPanel(new FlowLayout());
    JButton checkEligibilityBtn = new JButton("Check Eligibility");
    JButton applyLoanBtn = new JButton("Apply for Loan");

    checkEligibilityBtn.addActionListener(
        e -> checkLoanEligibility(customerIdField, loanAmountField));
    applyLoanBtn.addActionListener(
        e -> applyForLoan(customerIdField, loanAmountField, interestRateField));

    loanBtnPanel.add(checkEligibilityBtn);
    loanBtnPanel.add(applyLoanBtn);
    formPanel.add(loanBtnPanel, gbc);

    panel.add(formPanel, BorderLayout.NORTH);

    // Loan payment section
    JPanel paymentPanel = new JPanel(new GridBagLayout());
    paymentPanel.setBorder(BorderFactory.createTitledBorder("Loan Payment"));
    GridBagConstraints gbc2 = new GridBagConstraints();
    gbc2.insets = new Insets(5, 5, 5, 5);
    gbc2.fill = GridBagConstraints.HORIZONTAL;

    gbc2.gridx = 0;
    gbc2.gridy = 0;
    paymentPanel.add(new JLabel("Loan Account ID:"), gbc2);
    gbc2.gridx = 1;
    JTextField loanAccIdField = new JTextField(15);
    paymentPanel.add(loanAccIdField, gbc2);

    gbc2.gridx = 0;
    gbc2.gridy = 1;
    paymentPanel.add(new JLabel("Payment Amount:"), gbc2);
    gbc2.gridx = 1;
    JTextField paymentAmountField = new JTextField(15);
    paymentPanel.add(paymentAmountField, gbc2);

    gbc2.gridx = 0;
    gbc2.gridy = 2;
    gbc2.gridwidth = 2;
    JButton makePaymentBtn = new JButton("Make Payment");
    makePaymentBtn.addActionListener(e -> makeLoanPayment(loanAccIdField, paymentAmountField));
    paymentPanel.add(makePaymentBtn, gbc2);

    panel.add(paymentPanel, BorderLayout.CENTER);

    return panel;
  }

  private JPanel createCustomersPanel() {
    JPanel panel = new JPanel(new BorderLayout(10, 10));
    panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Table for customers
    String[] columns = {
      "Customer ID",
      "First Name",
      "Last Name",
      "National ID",
      "Email",
      "Phone Number",
      "Branch Code"
    };
    customerTableModel =
        new DefaultTableModel(columns, 0) {
          @Override
          public boolean isCellEditable(int row, int column) {
            return false;
          }
        };
    customerTable = new JTable(customerTableModel);
    JScrollPane scrollPane = new JScrollPane(customerTable);
    panel.add(scrollPane, BorderLayout.CENTER);

    // Control panel for buttons and search
    JPanel controlPanel = new JPanel(new BorderLayout());
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton refreshBtn = new JButton("Refresh Customers");
    JButton viewDetailsBtn = new JButton("View Details");
    JButton addCustomerBtn = new JButton("Add Customer");
    JButton editCustomerBtn = new JButton("Edit Customer");
    JButton deleteCustomerBtn = new JButton("Delete Customer");

    refreshBtn.addActionListener(e -> loadCustomers());
    viewDetailsBtn.addActionListener(e -> viewCustomerDetails());
    addCustomerBtn.addActionListener(e -> addCustomer());
    editCustomerBtn.addActionListener(e -> editCustomer());
    deleteCustomerBtn.addActionListener(e -> deleteCustomer());

    buttonPanel.add(refreshBtn);
    buttonPanel.add(viewDetailsBtn);
    buttonPanel.add(addCustomerBtn);
    buttonPanel.add(editCustomerBtn);
    buttonPanel.add(deleteCustomerBtn);
    controlPanel.add(buttonPanel, BorderLayout.WEST);

    // Search panel
    JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JTextField searchField = new JTextField(20);
    JButton searchBtn = new JButton("Search");
    searchBtn.addActionListener(e -> searchCustomers(searchField.getText()));
    searchPanel.add(new JLabel("Search by Name:"));
    searchPanel.add(searchField);
    searchPanel.add(searchBtn);
    controlPanel.add(searchPanel, BorderLayout.NORTH); // Changed from EAST to NORTH

    panel.add(
        controlPanel, BorderLayout.NORTH); // Changed from NORTH to SOUTH to adjust layout position

    // Initial load of customers
    loadCustomers();

    return panel;
  }

  private void loadAccounts() {
    accountTableModel.setRowCount(0);
    List<Account> accounts = accountService.getAllAccounts();

    for (Account acc : accounts) {
      Object[] row = {
        acc.getAccountId(),
        acc.getAccountNumber(),
        acc.getCustomerId(),
        acc.getAccountType(),
        acc.getBalance() + " " + acc.getCurrency(),
        acc.getStatus(),
        acc.getBranchCode()
      };
      accountTableModel.addRow(row);
    }
  }

  private void loadCustomers() {
    customerTableModel.setRowCount(0);
    List<Customer> customers = customerService.getAllCustomers();

    for (Customer customer : customers) {
      Object[] row = {
        customer.getCustomerId(),
        customer.getFirstName(),
        customer.getLastName(),
        customer.getNationalId(),
        customer.getEmail(),
        customer.getPhoneNumber(),
        customer.getBranchCode()
      };
      customerTableModel.addRow(row);
    }
  }

  private void viewCustomerDetails() {
    int selectedRow = customerTable.getSelectedRow();
    if (selectedRow == -1) {
      JOptionPane.showMessageDialog(
          this, "Please select a customer", "Info", JOptionPane.INFORMATION_MESSAGE);
      return;
    }

    Integer customerId = (Integer) customerTableModel.getValueAt(selectedRow, 0);
    java.util.Optional<Customer> customerOpt = customerService.getCustomerById(customerId);

    if (customerOpt.isPresent()) {
      Customer customer = customerOpt.get();
      String details =
          String.format(
              "Customer Details:\n\n"
                  + "Customer ID: %d\n"
                  + "Name: %s %s\n"
                  + "National ID: %s\n"
                  + "Email: %s\n"
                  + "Phone: %s\n"
                  + "Address: %s, %s, %s\n"
                  + "Branch: %s\n"
                  + "Registered At: %s",
              customer.getCustomerId(),
              customer.getFirstName(),
              customer.getLastName(),
              customer.getNationalId(),
              customer.getEmail(),
              customer.getPhoneNumber(),
              customer.getAddress(),
              customer.getCity(),
              customer.getCountry(),
              customer.getBranchCode(),
              customer.getRegisteredAt());

      JOptionPane.showMessageDialog(
          this, details, "Customer Details", JOptionPane.INFORMATION_MESSAGE);
    } else {
      JOptionPane.showMessageDialog(
          this, "Customer not found.", "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void addCustomer() {
    JTextField firstNameField = new JTextField();
    JTextField lastNameField = new JTextField();
    JTextField dobField = new JTextField("YYYY-MM-DD");
    JTextField nationalIdField = new JTextField();
    JTextField emailField = new JTextField();
    JTextField phoneField = new JTextField();
    JTextField addressField = new JTextField();
    JTextField cityField = new JTextField();
    JTextField countryField = new JTextField();
    JTextField branchCodeField = new JTextField();

    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
    panel.add(new JLabel("First Name:"));
    panel.add(firstNameField);
    panel.add(new JLabel("Last Name:"));
    panel.add(lastNameField);
    panel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
    panel.add(dobField);
    panel.add(new JLabel("National ID:"));
    panel.add(nationalIdField);
    panel.add(new JLabel("Email:"));
    panel.add(emailField);
    panel.add(new JLabel("Phone Number:"));
    panel.add(phoneField);
    panel.add(new JLabel("Address:"));
    panel.add(addressField);
    panel.add(new JLabel("City:"));
    panel.add(cityField);
    panel.add(new JLabel("Country:"));
    panel.add(countryField);
    panel.add(new JLabel("Branch Code:"));
    panel.add(branchCodeField);

    int result =
        JOptionPane.showConfirmDialog(
            this,
            panel,
            "Add New Customer",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      try {
        Customer newCustomer = new Customer();
        newCustomer.setFirstName(firstNameField.getText());
        newCustomer.setLastName(lastNameField.getText());
        newCustomer.setDateOfBirth(java.time.LocalDate.parse(dobField.getText()));
        newCustomer.setNationalId(nationalIdField.getText());
        newCustomer.setEmail(emailField.getText());
        newCustomer.setPhoneNumber(phoneField.getText());
        newCustomer.setAddress(addressField.getText());
        newCustomer.setCity(cityField.getText());
        newCustomer.setCountry(countryField.getText());
        newCustomer.setBranchCode(branchCodeField.getText());

        customerService.createCustomer(newCustomer);
        JOptionPane.showMessageDialog(
            this, "Customer added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        loadCustomers();
      } catch (SecurityException se) {
        JOptionPane.showMessageDialog(
            this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
      } catch (Exception e) {
        JOptionPane.showMessageDialog(
            this, "Error adding customer: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void editCustomer() {
    int selectedRow = customerTable.getSelectedRow();
    if (selectedRow == -1) {
      JOptionPane.showMessageDialog(
          this, "Please select a customer to edit.", "Info", JOptionPane.INFORMATION_MESSAGE);
      return;
    }

    Integer customerId = (Integer) customerTableModel.getValueAt(selectedRow, 0);
    Optional<Customer> customerOpt = customerService.getCustomerById(customerId);

    if (customerOpt.isPresent()) {
      Customer customer = customerOpt.get();

      JTextField firstNameField = new JTextField(customer.getFirstName());
      JTextField lastNameField = new JTextField(customer.getLastName());
      JTextField dobField = new JTextField(customer.getDateOfBirth().toString());
      JTextField nationalIdField = new JTextField(customer.getNationalId());
      JTextField emailField = new JTextField(customer.getEmail());
      JTextField phoneField = new JTextField(customer.getPhoneNumber());
      JTextField addressField = new JTextField(customer.getAddress());
      JTextField cityField = new JTextField(customer.getCity());
      JTextField countryField = new JTextField(customer.getCountry());
      JTextField branchCodeField = new JTextField(customer.getBranchCode());

      JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
      panel.add(new JLabel("First Name:"));
      panel.add(firstNameField);
      panel.add(new JLabel("Last Name:"));
      panel.add(lastNameField);
      panel.add(new JLabel("Date of Birth (YYYY-MM-DD):"));
      panel.add(dobField);
      panel.add(new JLabel("National ID:"));
      panel.add(nationalIdField);
      panel.add(new JLabel("Email:"));
      panel.add(emailField);
      panel.add(new JLabel("Phone Number:"));
      panel.add(phoneField);
      panel.add(new JLabel("Address:"));
      panel.add(addressField);
      panel.add(new JLabel("City:"));
      panel.add(cityField);
      panel.add(new JLabel("Country:"));
      panel.add(countryField);
      panel.add(new JLabel("Branch Code:"));
      panel.add(branchCodeField);

      int result =
          JOptionPane.showConfirmDialog(
              this,
              panel,
              "Edit Customer",
              JOptionPane.OK_CANCEL_OPTION,
              JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
        try {
          customer.setFirstName(firstNameField.getText());
          customer.setLastName(lastNameField.getText());
          customer.setDateOfBirth(java.time.LocalDate.parse(dobField.getText()));
          customer.setNationalId(nationalIdField.getText());
          customer.setEmail(emailField.getText());
          customer.setPhoneNumber(phoneField.getText());
          customer.setAddress(addressField.getText());
          customer.setCity(cityField.getText());
          customer.setCountry(countryField.getText());
          customer.setBranchCode(branchCodeField.getText());

          customerService.updateCustomer(customer);
          JOptionPane.showMessageDialog(
              this, "Customer updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
          loadCustomers();
        } catch (SecurityException se) {
          JOptionPane.showMessageDialog(
              this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
          JOptionPane.showMessageDialog(
              this,
              "Error updating customer: " + e.getMessage(),
              "Error",
              JOptionPane.ERROR_MESSAGE);
        }
      }
    } else {
      JOptionPane.showMessageDialog(
          this, "Customer not found.", "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void deleteCustomer() {
    int selectedRow = customerTable.getSelectedRow();
    if (selectedRow == -1) {
      JOptionPane.showMessageDialog(
          this, "Please select a customer to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
      return;
    }

    Integer customerId = (Integer) customerTableModel.getValueAt(selectedRow, 0);
    int confirm =
        JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this customer?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

    if (confirm == JOptionPane.YES_OPTION) {
      try {
        customerService.deleteCustomer(customerId);
        JOptionPane.showMessageDialog(
            this, "Customer deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        loadCustomers();
      } catch (SecurityException se) {
        JOptionPane.showMessageDialog(
            this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
      } catch (Exception e) {
        JOptionPane.showMessageDialog(
            this, "Error deleting customer: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void searchCustomers(String searchTerm) {
    customerTableModel.setRowCount(0);
    List<Customer> customers = customerService.searchCustomers(searchTerm);

    for (Customer customer : customers) {
      Object[] row = {
        customer.getCustomerId(),
        customer.getFirstName(),
        customer.getLastName(),
        customer.getNationalId(),
        customer.getEmail(),
        customer.getPhoneNumber(),
        customer.getBranchCode()
      };
      customerTableModel.addRow(row);
    }
  }

  private void createAccountForCustomer() {
    JTextField customerIdField = new JTextField();
    String[] accountTypes = {
      "SAVINGS", "CHECKING", "LOAN"
    }; // LOAN accounts are typically created via loan application
    JComboBox<String> accountTypeComboBox = new JComboBox<>(accountTypes);
    JTextField initialDepositField = new JTextField("0.00");
    JTextField interestRateField =
        new JTextField("0.00"); // For SAVINGS, CHECKING; LOAN has its own rate

    JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
    panel.add(new JLabel("Customer ID:"));
    panel.add(customerIdField);
    panel.add(new JLabel("Account Type:"));
    panel.add(accountTypeComboBox);
    panel.add(new JLabel("Initial Deposit:"));
    panel.add(initialDepositField);
    panel.add(new JLabel("Interest Rate (%):"));
    panel.add(interestRateField);

    int result =
        JOptionPane.showConfirmDialog(
            this,
            panel,
            "Create New Account",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);

    if (result == JOptionPane.OK_OPTION) {
      try {
        Integer customerId = Integer.parseInt(customerIdField.getText().trim());
        String accountType = (String) accountTypeComboBox.getSelectedItem();
        BigDecimal initialDeposit = new BigDecimal(initialDepositField.getText().trim());
        BigDecimal interestRate = new BigDecimal(interestRateField.getText().trim());

        // Fetch customer to get branch code
        Optional<Customer> customerOpt = customerService.getCustomerById(customerId);
        if (customerOpt.isEmpty()) {
          JOptionPane.showMessageDialog(
              this,
              "Customer not found with ID: " + customerId,
              "Error",
              JOptionPane.ERROR_MESSAGE);
          return;
        }
        String branchCode = customerOpt.get().getBranchCode();

        Account newAccount =
            accountService.createAccount(
                customerId, accountType, initialDeposit, branchCode, interestRate);
        JOptionPane.showMessageDialog(
            this,
            "Account created successfully!\nAccount Number: " + newAccount.getAccountNumber(),
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
        loadAccounts();
      } catch (SecurityException se) {
        JOptionPane.showMessageDialog(
            this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
      } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
            this,
            "Invalid input. Please check Customer ID, Deposit, and Interest Rate.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
      } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this, "Error creating account: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      } catch (Exception e) {
        JOptionPane.showMessageDialog(
            this,
            "An unexpected error occurred: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void viewAccountDetails() {
    int selectedRow = accountTable.getSelectedRow();
    if (selectedRow == -1) {
      JOptionPane.showMessageDialog(
          this, "Please select an account", "Info", JOptionPane.INFORMATION_MESSAGE);
      return;
    }

    Integer accountId = (Integer) accountTableModel.getValueAt(selectedRow, 0);
    java.util.Optional<Account> accountOpt = accountService.getAccountById(accountId);

    if (accountOpt.isPresent()) {
      Account account = accountOpt.get();
      String details =
          String.format(
              "Account Details:\n\n"
                  + "Account ID: %d\n"
                  + "Account Number: %s\n"
                  + "Customer ID: %d\n"
                  + "Type: %s\n"
                  + "Balance: %s %s\n"
                  + "Status: %s\n"
                  + "Branch: %s\n"
                  + "Interest Rate: %s%%",
              account.getAccountId(),
              account.getAccountNumber(),
              account.getCustomerId(),
              account.getAccountType(),
              account.getBalance(),
              account.getCurrency(),
              account.getStatus(),
              account.getBranchCode(),
              account.getInterestRate());

      JOptionPane.showMessageDialog(
          this, details, "Account Details", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private void performDeposit(
      JTextField accountIdField, JTextField amountField, JTextField descField) {
    try {
      Integer accountId = Integer.parseInt(accountIdField.getText().trim());
      BigDecimal amount = new BigDecimal(amountField.getText().trim());
      String description = descField.getText().trim();

      boolean success =
          transactionService.deposit(accountId, amount, description, currentUser.getUserId());

      if (success) {
        JOptionPane.showMessageDialog(
            this, "Deposit successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        accountIdField.setText("");
        amountField.setText("");
        descField.setText("");
        loadAccounts();
      } else {
        JOptionPane.showMessageDialog(
            this, "Deposit failed. Check console for details.", "Error", JOptionPane.ERROR_MESSAGE);
      }
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(
          this,
          "Invalid input. Please check account ID and amount.",
          "Error",
          JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) { // Catch SQLException here
      JOptionPane.showMessageDialog(
          this, "Deposit failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      e.printStackTrace(); // Print stack trace for debugging
    } catch (SecurityException se) {
      JOptionPane.showMessageDialog(
          this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void performWithdrawal(
      JTextField accountIdField, JTextField amountField, JTextField descField) {
    try {
      Integer accountId = Integer.parseInt(accountIdField.getText().trim());
      BigDecimal amount = new BigDecimal(amountField.getText().trim());
      String description = descField.getText().trim();

      boolean success =
          transactionService.withdraw(accountId, amount, description, currentUser.getUserId());

      if (success) {
        JOptionPane.showMessageDialog(
            this, "Withdrawal successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        accountIdField.setText("");
        amountField.setText("");
        descField.setText("");
        loadAccounts();
      } else {
        JOptionPane.showMessageDialog(
            this,
            "Withdrawal failed. Check console for details.\nPossible reason: Insufficient balance.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(
          this,
          "Invalid input. Please check account ID and amount.",
          "Error",
          JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) { // Catch SQLException here
      JOptionPane.showMessageDialog(
          this, "Withdrawal failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      e.printStackTrace(); // Print stack trace for debugging
    } catch (SecurityException se) {
      JOptionPane.showMessageDialog(
          this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void performTransfer(
      JTextField fromAccountField, JTextField amountField, JTextField descField) {
    String toAccountStr = JOptionPane.showInputDialog(this, "Enter destination Account ID:");
    if (toAccountStr == null || toAccountStr.trim().isEmpty()) {
      return;
    }

    try {
      Integer fromAccountId = Integer.parseInt(fromAccountField.getText().trim());
      Integer toAccountId = Integer.parseInt(toAccountStr.trim());
      BigDecimal amount = new BigDecimal(amountField.getText().trim());
      String description = descField.getText().trim();

      boolean success =
          transactionService.transfer(
              fromAccountId, toAccountId, amount, description, currentUser.getUserId());

      if (success) {
        JOptionPane.showMessageDialog(
            this, "Transfer successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        fromAccountField.setText("");
        amountField.setText("");
        descField.setText("");
        loadAccounts();
      } else {
        JOptionPane.showMessageDialog(
            this,
            "Transfer failed. Check console for details.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(
          this,
          "Invalid input. Please check account IDs and amount.",
          "Error",
          JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) { // Catch SQLException here
      JOptionPane.showMessageDialog(
          this, "Transfer failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
      e.printStackTrace(); // Print stack trace for debugging
    } catch (SecurityException se) {
      JOptionPane.showMessageDialog(
          this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void viewTransactionHistory(JTextField accountIdField) {
    try {
      Integer accountId = Integer.parseInt(accountIdField.getText().trim());
      List<Transaction> transactions = transactionService.getAccountTransactions(accountId);

      String[] columns = {"ID", "Type", "Amount", "Balance After", "Date", "Status"};
      DefaultTableModel model = new DefaultTableModel(columns, 0);

      for (Transaction txn : transactions) {
        Object[] row = {
          txn.getTransactionId(),
          txn.getTransactionType(),
          txn.getAmount(),
          txn.getBalanceAfter(),
          txn.getTransactionDate(),
          txn.getStatus()
        };
        model.addRow(row);
      }

      JTable table = new JTable(model);
      JScrollPane scrollPane = new JScrollPane(table);
      scrollPane.setPreferredSize(new Dimension(600, 300));

      JOptionPane.showMessageDialog(
          this, scrollPane, "Transaction History", JOptionPane.INFORMATION_MESSAGE);
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Invalid Account ID", "Error", JOptionPane.ERROR_MESSAGE);
    } catch (SQLException e) { // Catch SQLException here
      JOptionPane.showMessageDialog(
          this,
          "Error fetching transaction history: " + e.getMessage(),
          "Error",
          JOptionPane.ERROR_MESSAGE);
      e.printStackTrace(); // Print stack trace for debugging
    } catch (SecurityException se) {
      JOptionPane.showMessageDialog(
          this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void checkLoanEligibility(JTextField customerIdField, JTextField loanAmountField) {
    try {
      Integer customerId = Integer.parseInt(customerIdField.getText().trim());
      BigDecimal loanAmount = new BigDecimal(loanAmountField.getText().trim());

      boolean eligible = accountService.isEligibleForLoan(customerId, loanAmount);
      BigDecimal maxLoan = accountService.getMaximumLoanAmount(customerId);

      String message;
      if (eligible) {
        message =
            String.format(
                "Customer is ELIGIBLE for a loan of %s RWF\n\nMaximum loan amount: %s RWF",
                loanAmount, maxLoan);
        JOptionPane.showMessageDialog(
            this, message, "Loan Eligibility - APPROVED", JOptionPane.INFORMATION_MESSAGE);
      } else {
        message =
            String.format(
                "Customer is NOT ELIGIBLE for a loan of %s RWF\n\nMaximum loan amount: %s RWF\n\n"
                    + "Requirements:\n- Minimum balance: 100,000 RWF\n- Maximum loan: 3x total balance",
                loanAmount, maxLoan);
        JOptionPane.showMessageDialog(
            this, message, "Loan Eligibility - DENIED", JOptionPane.WARNING_MESSAGE);
      }
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Invalid input", "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void applyForLoan(
      JTextField customerIdField, JTextField loanAmountField, JTextField interestRateField) {
    try {
      Integer customerId = Integer.parseInt(customerIdField.getText().trim());
      BigDecimal loanAmount = new BigDecimal(loanAmountField.getText().trim());
      BigDecimal interestRate = new BigDecimal(interestRateField.getText().trim());

      Account loanAccount =
          accountService.createLoanAccount(
              customerId,
              loanAmount,
              currentUser.getBranchCode(),
              interestRate,
              currentUser.getUserId());

      String message =
          String.format(
              "Loan approved and disbursed!\n\n"
                  + "Loan Account Number: %s\n"
                  + "Amount: %s RWF\n"
                  + "Interest Rate: %s%%",
              loanAccount.getAccountNumber(), loanAmount, interestRate);

      JOptionPane.showMessageDialog(
          this, message, "Loan Approved", JOptionPane.INFORMATION_MESSAGE);
      customerIdField.setText("");
      loanAmountField.setText("");
      loadAccounts();
    } catch (SQLException e) {
      JOptionPane.showMessageDialog(
          this, "Loan application failed:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    } catch (SecurityException se) {
      JOptionPane.showMessageDialog(
          this, se.getMessage(), "Permission Denied", JOptionPane.ERROR_MESSAGE);
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Invalid input", "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void makeLoanPayment(JTextField loanAccIdField, JTextField paymentAmountField) {
    try {
      Integer loanAccountId = Integer.parseInt(loanAccIdField.getText().trim());
      BigDecimal paymentAmount = new BigDecimal(paymentAmountField.getText().trim());

      boolean success =
          accountService.makeLoanPayment(loanAccountId, paymentAmount, currentUser.getUserId());

      if (success) {
        JOptionPane.showMessageDialog(
            this, "Loan payment successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        loanAccIdField.setText("");
        paymentAmountField.setText("");
        loadAccounts();
      } else {
        JOptionPane.showMessageDialog(
            this,
            "Loan payment failed. Check console for details.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    } catch (NumberFormatException e) {
      JOptionPane.showMessageDialog(this, "Invalid input", "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void logout() {
    int choice =
        JOptionPane.showConfirmDialog(
            this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
    if (choice == JOptionPane.YES_OPTION) {
      this.dispose();
      LoginView loginView = new LoginView();
      loginView.setVisible(true);
    }
  }
}
