package com.expensetracker.manager;

import com.expensetracker.database.DatabaseManager;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.sql.SQLException;
import java.util.List;

/**
 * Business logic layer between the UI and the database.
 * OOP: Abstraction, the UI never touches SQL directly.
 */
public class ExpenseManager {

    private final DatabaseManager db;

    public ExpenseManager(DatabaseManager db) {
        this.db = db;
    }

    public List<Category> getCategories() {
        try {
            return db.getAllCategories(); 
        }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Expense> getAllExpenses() {
        try { 
            return db.getAllExpenses(); 
        }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public Expense addExpense(double amount, String date, String description, Category category) {
        validate(amount, date);
        try {
            int id = db.insertExpense(amount, date, description, category.getId());
            return new Expense(id, amount, date, description, category);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void updateExpense(int id, double amount, String date, String description, Category category) {
        validate(amount, date);
        try { 
            db.updateExpense(id, amount, date, description, category.getId()); 
        }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public void deleteExpense(int id) {
        try { 
            db.deleteExpense(id); 
        }
        catch (SQLException e) { throw new RuntimeException(e); }
    }

    public List<Expense> filter(Category category, String from, String to) {
        boolean hasCat = category != null;
        boolean hasDate = from != null && !from.isEmpty() && to != null && !to.isEmpty();
        try {
            if (hasCat && hasDate) return db.getFiltered(category.getId(), from, to);
            if (hasCat) return db.getByCategory(category.getId());
            if (hasDate) return db.getByDateRange(from, to);
            return db.getAllExpenses();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public double computeTotal(List<Expense> list) {
        return list.stream().mapToDouble(Expense::getAmount).sum();
    }

    private void validate(double amount, String date) {
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
        if (date == null || !date.matches("\\d{4}-\\d{2}-\\d{2}"))
            throw new IllegalArgumentException("Date must be in YYYY-MM-DD format.");
    }
}
