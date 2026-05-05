package com.expensetracker.ui;

import com.expensetracker.manager.ExpenseManager;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Main application window built with Swing.
 * OOP: Encapsulation — all UI components are private.
 */
public class MainFrame extends JFrame {

    private final ExpenseManager manager;

    private ExpenseTableModel tableModel;
    private JTable table;
    private JComboBox<Object> filterCategory;  // Object so we can add "All" string
    private JTextField filterFrom;
    private JTextField filterTo;
    private JLabel totalLabel;

    public MainFrame(ExpenseManager manager) {
        this.manager = manager;

        setTitle("Personal Expense Tracker");
        setSize(900, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildActionBar(), BorderLayout.SOUTH);

        refreshTable();
    }

    private JPanel buildHeader() {
        JLabel title = new JLabel("Personal Expense Tracker", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 118, 210));
        header.add(title, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildCenter() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.add(buildFilterBar(), BorderLayout.NORTH);
        panel.add(buildTable(),     BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFilterBar() {
        filterCategory = new JComboBox<>();
        filterCategory.addItem("All Categories");
        manager.getCategories().forEach(filterCategory::addItem);
        filterCategory.setPreferredSize(new Dimension(160, 28));

        filterFrom = new JTextField(10);
        filterFrom.setToolTipText("YYYY-MM-DD");
        filterTo   = new JTextField(10);
        filterTo.setToolTipText("YYYY-MM-DD");

        JButton filterBtn = makeButton("Filter", new Color(25, 118, 210));
        JButton clearBtn  = makeButton("Clear",  new Color(120, 120, 120));

        filterBtn.addActionListener(e -> applyFilter());
        clearBtn.addActionListener(e  -> clearFilter());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bar.setBackground(new Color(227, 242, 253));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(187, 222, 251)));

        bar.add(new JLabel("Category:"));  bar.add(filterCategory);
        bar.add(new JLabel("From:"));      bar.add(filterFrom);
        bar.add(new JLabel("To:"));        bar.add(filterTo);
        bar.add(filterBtn);
        bar.add(clearBtn);

        return bar;
    }

    private JScrollPane buildTable() {
        tableModel = new ExpenseTableModel();
        table = new JTable(tableModel);

        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(new Color(25, 118, 210));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (isSelected) {
                    setBackground(new Color(187, 222, 251));
                    setForeground(Color.BLACK);
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 249, 249));
                    setForeground(Color.BLACK);
                }
                return this;
            }
        });

        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(300);

        return new JScrollPane(table);
    }

    private JPanel buildActionBar() {
        JButton addBtn    = makeButton("+ Add",  new Color(67, 160, 71));
        JButton editBtn   = makeButton("Edit",   new Color(251, 140, 0));
        JButton deleteBtn = makeButton("Delete", new Color(229, 57, 53));

        addBtn.addActionListener(e    -> handleAdd());
        editBtn.addActionListener(e   -> handleEdit());
        deleteBtn.addActionListener(e -> handleDelete());

        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 15));
        totalLabel.setForeground(new Color(21, 101, 192));

        JPanel left  = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        left.setOpaque(false);
        left.add(addBtn);
        left.add(editBtn);
        left.add(deleteBtn);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        right.setOpaque(false);
        right.add(totalLabel);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(250, 250, 250));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(224, 224, 224)));
        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void handleAdd() {
        List<Category> cats = manager.getCategories();
        ExpenseFormDialog dialog = new ExpenseFormDialog(this, "Add Expense", cats, null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            manager.addExpense(
                dialog.getAmount(), dialog.getDate(),
                dialog.getDescription(), dialog.getCategory()
            );
            refreshTable();
        }
    }

    private void handleEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an expense to edit.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Expense selected = tableModel.getExpenseAt(row);
        List<Category> cats = manager.getCategories();

        ExpenseFormDialog dialog = new ExpenseFormDialog(this, "Edit Expense", cats, selected);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            manager.updateExpense(
                selected.getId(), dialog.getAmount(), dialog.getDate(),
                dialog.getDescription(), dialog.getCategory()
            );
            refreshTable();
        }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an expense to delete.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Expense selected = tableModel.getExpenseAt(row);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete expense of $" + String.format("%.2f", selected.getAmount()) +
            " on " + selected.getDate() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteExpense(selected.getId());
            refreshTable();
        }
    }

    private void applyFilter() {
        Object selected = filterCategory.getSelectedItem();
        Category cat = (selected instanceof Category) ? (Category) selected : null;
        String from  = filterFrom.getText().trim();
        String to    = filterTo.getText().trim();

        List<Expense> result = manager.filter(cat, from, to);
        tableModel.setExpenses(result);
        totalLabel.setText(String.format("Total: $%.2f", manager.computeTotal(result)));
    }

    private void clearFilter() {
        filterCategory.setSelectedIndex(0);
        filterFrom.setText("");
        filterTo.setText("");
        refreshTable();
    }

    private void refreshTable() {
        List<Expense> expenses = manager.getAllExpenses();
        tableModel.setExpenses(expenses);
        totalLabel.setText(String.format("Total: $%.2f", manager.computeTotal(expenses)));
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(90, 30));
        return btn;
    }
}
