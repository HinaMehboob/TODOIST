package com.mycompany.todoapp;

import com.mycompany.todoapp.ui.DashboardFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * The main entry point for the ToDo Desktop Application.
 */
public class MainApp {
    public static void main(String[] args) {
        // Use the system look and feel for a more native appearance (optional)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Could not set System Look and Feel.");
        }

        // All Swing UI operations must be run on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new DashboardFrame();
        });
    }
}