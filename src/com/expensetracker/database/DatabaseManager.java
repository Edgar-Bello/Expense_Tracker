package com.expensetracker.database;

import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles ALL SQL operations via JDBC.
 * OOP: Abstraction, nothing outside this class ever writes SQL.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:expense_tracker.db";
    private Connection connection;

    public void connect() throws SQLException { // Connect to the SQLite database (or create it if it doesn't exist)
        try {
            Class.forName("org.sqlite.JDBC"); //Manually loads the driver class
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite driver not found. Make sure the jar is in the lib/ folder.", e);
        }
        connection = DriverManager.getConnection(DB_URL);
        connection.createStatement().execute("PRAGMA foreign_keys = ON;"); //Enforces the relationship between expenses and categories
        initSchema();
        System.out.println("Database ready: expense_tracker.db");
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed())
                connection.close();
        } catch (SQLException e) {
            System.err.println("Error closing DB: " + e.getMessage());
        }
    }

    private void initSchema() throws SQLException { // Create tables if they don't exist
        Statement s = connection.createStatement();

        s.execute(
            "CREATE TABLE IF NOT EXISTS categories (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  name TEXT NOT NULL UNIQUE" +
            ");"
        );

        s.execute(
            "CREATE TABLE IF NOT EXISTS expenses (" +
            "  id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "  amount REAL NOT NULL," +
            "  date TEXT NOT NULL," +
            "  description TEXT," +
            "  category_id INTEGER NOT NULL," +
            "  FOREIGN KEY (category_id) REFERENCES categories(id)" +
            ");"
        );

        seedCategories();
    }

    private void seedCategories() throws SQLException { // Insert default categories if they don't exist
        String sql = "INSERT OR IGNORE INTO categories (name) VALUES (?);";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (String name : new String[]{
                    "Food", "Transport", "Housing",
                    "Entertainment", "Healthcare", "Shopping", "Other"}) {
                ps.setString(1, name);
                ps.executeUpdate();
            }
        }
    }

    public List<Category> getAllCategories() throws SQLException { //Read the categories from the database
        List<Category> list = new ArrayList<>();
        try (ResultSet rs = connection.createStatement()
                .executeQuery("SELECT id, name FROM categories ORDER BY name;")) {
            while (rs.next())
                list.add(new Category(rs.getInt("id"), rs.getString("name")));
        }
        return list;
    }

    public List<Expense> getAllExpenses() throws SQLException { //Read the expenses from the database
        String sql =
            "SELECT e.id, e.amount, e.date, e.description, c.id AS cat_id, c.name AS cat_name " +
            "FROM expenses e JOIN categories c ON e.category_id = c.id " +
            "ORDER BY e.date DESC;";
        return runQuery(connection.createStatement().executeQuery(sql));
    }

    public List<Expense> getByCategory(int categoryId) throws SQLException { //Read the expenses by category from the database
        String sql =
            "SELECT e.id, e.amount, e.date, e.description, c.id AS cat_id, c.name AS cat_name " +
            "FROM expenses e JOIN categories c ON e.category_id = c.id " +
            "WHERE e.category_id = ? ORDER BY e.date DESC;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            return runQuery(ps.executeQuery());
        }
    }

    public List<Expense> getByDateRange(String from, String to) throws SQLException { //Read the expenses by date range from the database
        String sql =
            "SELECT e.id, e.amount, e.date, e.description, c.id AS cat_id, c.name AS cat_name " +
            "FROM expenses e JOIN categories c ON e.category_id = c.id " +
            "WHERE e.date BETWEEN ? AND ? ORDER BY e.date DESC;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, from);
            ps.setString(2, to);
            return runQuery(ps.executeQuery());
        }
    }

    public List<Expense> getFiltered(int categoryId, String from, String to) throws SQLException { //Read the expenses by category and date range from the database
        String sql =
            "SELECT e.id, e.amount, e.date, e.description, c.id AS cat_id, c.name AS cat_name " +
            "FROM expenses e JOIN categories c ON e.category_id = c.id " +
            "WHERE e.category_id = ? AND e.date BETWEEN ? AND ? ORDER BY e.date DESC;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ps.setString(2, from);
            ps.setString(3, to);
            return runQuery(ps.executeQuery());
        }
    }

    public int insertExpense(double amount, String date, String description, int categoryId) throws SQLException { //Insert a new expense into the database and return the generated ID
        String sql = "INSERT INTO expenses (amount, date, description, category_id) VALUES (?,?,?,?);";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDouble(1, amount);
            ps.setString(2, date);
            ps.setString(3, description);
            ps.setInt(4, categoryId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getInt(1) : -1;
        }
    }

    public void updateExpense(int id, double amount, String date, String description, int categoryId) throws SQLException { //Update an existing expense in the database
        String sql = "UPDATE expenses SET amount=?, date=?, description=?, category_id=? WHERE id=?;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setString(2, date);
            ps.setString(3, description);
            ps.setInt(4, categoryId);
            ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void deleteExpense(int id) throws SQLException { //Delete an expense from the database
        String sql = "DELETE FROM expenses WHERE id=?;";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public double getTotal() throws SQLException { //Calculate the total amount of all expenses in the database
        try (ResultSet rs = connection.createStatement()
                .executeQuery("SELECT COALESCE(SUM(amount),0) FROM expenses;")) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    private List<Expense> runQuery(ResultSet rs) throws SQLException { //Utility method to convert a ResultSet into a List of Expense objects
        List<Expense> list = new ArrayList<>();
        while (rs.next()) {
            Category cat = new Category(rs.getInt("cat_id"), rs.getString("cat_name"));
            list.add(new Expense(
                rs.getInt("id"), rs.getDouble("amount"),
                rs.getString("date"), rs.getString("description"), cat
            ));
        }
        return list;
    }
}
