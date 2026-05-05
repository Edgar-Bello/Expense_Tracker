package com.expensetracker;

import com.expensetracker.database.DatabaseManager;
import com.expensetracker.manager.ExpenseManager;
import com.expensetracker.ui.MainFrame;

import javax.swing.*;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        // Connect to the database
        DatabaseManager db = new DatabaseManager();
        try {
            db.connect();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Could not connect to database:\n" + e.getMessage(),
                "Startup Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ExpenseManager manager = new ExpenseManager(db);

        // Launch the Swing window on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(manager);
            frame.setVisible(true);
        });

        // Close the database when the JVM shuts down
        Runtime.getRuntime().addShutdownHook(new Thread(db::disconnect));
    }
}
