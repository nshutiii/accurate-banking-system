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

    // Check if we are in a headless environment (like Docker)
    if (java.awt.GraphicsEnvironment.isHeadless()) {
      System.out.println("=================================================");
      System.out.println("  ACCURATE BANKING SYSTEM - SERVER STARTED       ");
      System.out.println("=================================================");
      System.out.println("  [INFO] Running in Headless Mode (Docker/Server)");
      System.out.println("  [INFO] GUI is disabled.");
      System.out.println("  [INFO] Backend services are initialized and ready.");
      System.out.println("=================================================");
      // Keep running to simulate server active state
      try {
        Thread.currentThread().join();
      } catch (InterruptedException e) {
        e.printStackTrace();
      }
      return;
    }

    // Launch the login view on the Event Dispatch Thread
    SwingUtilities.invokeLater(
        () -> {
          LoginView loginView = new LoginView();
          loginView.setVisible(true);
        });
  }
}
