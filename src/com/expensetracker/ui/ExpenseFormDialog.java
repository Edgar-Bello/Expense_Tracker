package com.expensetracker.ui;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Modal dialog for adding or editing an expense.
 * OOP: Encapsulation — form data is kept private, exposed only via getResult().
 */
public class ExpenseFormDialog extends JDialog {

    private JTextField amountField;
    private JComboBox<Category> categoryCombo;
    private JTextField dateField;
    private JTextField descField;

    private boolean saved = false;

    public ExpenseFormDialog(Frame parent, String title,
        List<Category> categories, Expense existing) {
        super(parent, title, true); // true = modal

        setLayout(new BorderLayout(10, 10));
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));

        amountField = new JTextField();
        categoryCombo = new JComboBox<>(categories.toArray(new Category[0]));
        dateField = new JTextField(LocalDate.now().toString());
        descField = new JTextField();

        form.add(new JLabel("Amount ($):"));       
        form.add(amountField);
        form.add(new JLabel("Category:"));         
        form.add(categoryCombo);
        form.add(new JLabel("Date (YYYY-MM-DD):")); 
        form.add(dateField);
        form.add(new JLabel("Description:"));      
        form.add(descField);

        if (existing != null) {
            amountField.setText(String.valueOf(existing.getAmount()));
            dateField.setText(existing.getDate());
            descField.setText(existing.getDescription() != null ? existing.getDescription() : "");
            for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                if (categoryCombo.getItemAt(i).getId() == existing.getCategory().getId()) {
                    categoryCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.setBackground(new Color(67, 160, 71));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);

        cancelBtn.setBackground(new Color(158, 158, 158));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.add(saveBtn);
        buttons.add(cancelBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void onSave() {
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter a valid positive number for Amount.",
                "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String date = dateField.getText().trim();
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this,
                "Date must be in YYYY-MM-DD format (e.g. 2024-05-01).",
                "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        saved = true;
        dispose();
    }

    public boolean isSaved(){ 
        return saved; 
    }

    public double getAmount(){ 
        return Double.parseDouble(amountField.getText().trim()); 
    }

    public Category getCategory(){ 
        return (Category) categoryCombo.getSelectedItem(); 
    }

    public String getDate(){ 
        return dateField.getText().trim(); 
    }

    public String getDescription(){ 
        return descField.getText().trim(); 
    }
}
