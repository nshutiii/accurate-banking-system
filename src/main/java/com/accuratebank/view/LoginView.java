package com.accuratebank.view;

import com.accuratebank.controller.AuthenticationService;
import com.accuratebank.dao.UserDAOImpl;
import com.accuratebank.model.User;
import java.awt.*;
import java.util.Optional;
import javax.swing.*;

/** Login form for the Accurate Banking System */
public class LoginView extends JFrame {

  private JTextField usernameField;
  private JPasswordField passwordField;
  private JButton loginButton;
  private JButton exitButton;

  public LoginView() {
    initComponents();
  }

  private void initComponents() {
    setTitle("Accurate Banking System - Login");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(400, 300);
    setLocationRelativeTo(null);
    setResizable(false);

    // Main panel
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    // Title
    JLabel titleLabel = new JLabel("Accurate Banking System", SwingConstants.CENTER);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
    mainPanel.add(titleLabel, BorderLayout.NORTH);

    // Form panel
    JPanel formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    // Username
    gbc.gridx = 0;
    gbc.gridy = 0;
    formPanel.add(new JLabel("Username:"), gbc);

    gbc.gridx = 1;
    gbc.weightx = 1.0;
    usernameField = new JTextField(20);
    formPanel.add(usernameField, gbc);

    // Password
    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Password:"), gbc);

    gbc.gridx = 1;
    gbc.weightx = 1.0;
    passwordField = new JPasswordField(20);
    formPanel.add(passwordField, gbc);

    mainPanel.add(formPanel, BorderLayout.CENTER);

    // Button panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    loginButton = new JButton("Login");
    JButton registerButton = new JButton("Register");
    exitButton = new JButton("Exit");

    loginButton.addActionListener(e -> handleLogin());
    registerButton.addActionListener(e -> openRegisterView());
    exitButton.addActionListener(e -> System.exit(0));

    buttonPanel.add(loginButton);
    buttonPanel.add(registerButton);
    buttonPanel.add(exitButton);

    mainPanel.add(buttonPanel, BorderLayout.SOUTH);

    add(mainPanel);
  }

  private void openRegisterView() {
    this.dispose();
    new RegistrationView().setVisible(true);
  }

  private void handleLogin() {
    String username = usernameField.getText();
    String password = new String(passwordField.getPassword());

    if (username.isEmpty() || password.isEmpty()) {
      JOptionPane.showMessageDialog(
          this,
          "Please enter both username and password.",
          "Validation Error",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    // Authenticate user
    // In a real application, AuthenticationService would be injected
    AuthenticationService authService = new AuthenticationService(new UserDAOImpl());

    Optional<User> userOpt = authService.authenticate(username, password);

    if (userOpt.isPresent()) {
      User user = userOpt.get();

      // Clear password field
      passwordField.setText("");

      // Close login window
      this.setVisible(false);

      // Open dashboard
      DashboardView dashboard = new DashboardView(user);
      dashboard.setVisible(true);

      // Dispose login window
      this.dispose();
    } else {
      JOptionPane.showMessageDialog(
          this,
          "Invalid username or password.\nPlease try again.",
          "Login Failed",
          JOptionPane.ERROR_MESSAGE);
      passwordField.setText("");
      passwordField.requestFocus();
    }
  }

  public JTextField getUsernameField() {
    return usernameField;
  }

  public JPasswordField getPasswordField() {
    return passwordField;
  }

  public JButton getLoginButton() {
    return loginButton;
  }
}
