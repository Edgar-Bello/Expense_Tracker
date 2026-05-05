package com.expensetracker.ui;

import com.expensetracker.model.Expense;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom table model for the JTable.
 * Extends AbstractTableModel so Swing knows how to render our Expense objects.
 * OOP: Inheritance (extends AbstractTableModel), Encapsulation.
 */
public class ExpenseTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"ID", "Amount ($)", "Category", "Date", "Description"};

    private List<Expense> expenses = new ArrayList<>();

    public void setExpenses(List<Expense> list) {
        this.expenses = list;
        fireTableDataChanged(); // tells JTable to repaint
    }

    public Expense getExpenseAt(int row) {
        return expenses.get(row);
    }

    @Override 
    public int getRowCount(){ 
        return expenses.size(); 
    }

    @Override 
    public int getColumnCount(){ 
        return COLUMNS.length; 
    }

    @Override 
    public String getColumnName(int col){ 
        return COLUMNS[col]; 
    }

    @Override 
    public boolean isCellEditable(int row, int col){ 
        return false; 
    }

    @Override
    public Object getValueAt(int row, int col) {
        Expense e = expenses.get(row);
        return switch (col) {
            case 0 -> e.getId();
            case 1 -> String.format("%.2f", e.getAmount());
            case 2 -> e.getCategoryName();
            case 3 -> e.getDate();
            case 4 -> e.getDescription() != null ? e.getDescription() : "";
            default -> "";
        };
    }
}
