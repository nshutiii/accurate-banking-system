package com.accuratebank;

import com.accuratebank.view.LoginView;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main entry point for the Accurate Banking System
 *
 * @author Kevi Nshuti (Requirements Lead)
 * @version 1.0.0
 */
public class Main {
  public static void main(String[] args) {
    // Set system look and feel
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Launch the login view on the Event Dispatch Thread
    SwingUtilities.invokeLater(
        () -> {
          LoginView loginView = new LoginView();
          loginView.setVisible(true);
        });
  }
}
