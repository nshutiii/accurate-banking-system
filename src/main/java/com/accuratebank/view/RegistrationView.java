package com.accuratebank.view;

import com.accuratebank.controller.AuthenticationService;
import com.accuratebank.dao.UserDAOImpl;
import com.accuratebank.model.User;
import com.accuratebank.model.enums.Role;
import java.awt.*;
import javax.swing.*;

public class RegistrationView extends JFrame {

  private JTextField usernameField;
  private JPasswordField passwordField;
  private JTextField fullNameField;
  private JTextField emailField;
  private JTextField branchCodeField;
  private JComboBox<String> roleComboBox;
  private JButton registerButton;
  private JButton backToLoginButton;

  public RegistrationView() {
    initComponents();
  }

  private void initComponents() {
    setTitle("Accurate Banking System - Register");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(450, 450);
    setLocationRelativeTo(null);
    setResizable(false);

    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JLabel titleLabel = new JLabel("Create New User", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
    mainPanel.add(titleLabel, BorderLayout.NORTH);

    JPanel formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Username
    gbc.gridx = 0;
    gbc.gridy = 0;
    formPanel.add(new JLabel("Username:"), gbc);
    gbc.gridx = 1;
    usernameField = new JTextField(20);
    formPanel.add(usernameField, gbc);

    // Password
    gbc.gridx = 0;
    gbc.gridy = 1;
    formPanel.add(new JLabel("Password:"), gbc);
    gbc.gridx = 1;
    passwordField = new JPasswordField(20);
    formPanel.add(passwordField, gbc);

    // Full Name
    gbc.gridx = 0;
    gbc.gridy = 2;
    formPanel.add(new JLabel("Full Name:"), gbc);
    gbc.gridx = 1;
    fullNameField = new JTextField(20);
    formPanel.add(fullNameField, gbc);

    // Email
    gbc.gridx = 0;
    gbc.gridy = 3;
    formPanel.add(new JLabel("Email:"), gbc);
    gbc.gridx = 1;
    emailField = new JTextField(20);
    formPanel.add(emailField, gbc);

    // Branch Code
    gbc.gridx = 0;
    gbc.gridy = 4;
    formPanel.add(new JLabel("Branch Code:"), gbc);
    gbc.gridx = 1;
    branchCodeField = new JTextField(20);
    formPanel.add(branchCodeField, gbc);

    // Role
    gbc.gridx = 0;
    gbc.gridy = 5;
    formPanel.add(new JLabel("Role:"), gbc);
    gbc.gridx = 1;
    String[] roles =
        java.util.Arrays.stream(com.accuratebank.model.enums.Role.values())
            .map(Enum::name)
            .toArray(String[]::new);
    roleComboBox = new JComboBox<>(roles);
    formPanel.add(roleComboBox, gbc);

    mainPanel.add(formPanel, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    registerButton = new JButton("Register");
    backToLoginButton = new JButton("Back to Login");

    registerButton.addActionListener(e -> handleRegister());
    backToLoginButton.addActionListener(e -> openLoginView());

    buttonPanel.add(registerButton);
    buttonPanel.add(backToLoginButton);

    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    add(mainPanel);
  }

  private void handleRegister() {
    String username = usernameField.getText();
    String password = new String(passwordField.getPassword());
    String fullName = fullNameField.getText();
    String email = emailField.getText();
    String branchCode = branchCodeField.getText();
    String role = (String) roleComboBox.getSelectedItem();

    if (username.isEmpty()
        || password.isEmpty()
        || fullName.isEmpty()
        || email.isEmpty()
        || branchCode.isEmpty()) {
      JOptionPane.showMessageDialog(
          this, "Please fill in all fields.", "Validation Error", JOptionPane.WARNING_MESSAGE);
      return;
    }

    // NOTE: In a real application, more robust validation would be needed.

    User newUser = new User();
    newUser.setUsername(username);
    newUser.setPasswordHash(password); // The service will handle hashing
    newUser.setFullName(fullName);
    newUser.setEmail(email);
    newUser.setBranchCode(branchCode);
    newUser.setRole(Role.valueOf(role));
    newUser.setActive(true);

    // In a real application, AuthenticationService would be injected
    AuthenticationService authService = new AuthenticationService(new UserDAOImpl());
    try {
      authService.registerUser(newUser);
      JOptionPane.showMessageDialog(
          this,
          "Registration successful! Please log in.",
          "Success",
          JOptionPane.INFORMATION_MESSAGE);
      openLoginView();
    } catch (Exception e) {
      JOptionPane.showMessageDialog(
          this, "Registration failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void openLoginView() {
    this.dispose();
    LoginView loginView = new LoginView();
    loginView.setVisible(true);
  }
}
