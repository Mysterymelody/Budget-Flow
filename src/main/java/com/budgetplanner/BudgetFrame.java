package com.budgetplanner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.sql.*;
import java.time.LocalDate;
import java.util.Locale;

public class BudgetFrame extends JFrame {

    private final int userId;
    private final String fullName;

    private final LocalDate currentMonth =
            LocalDate.now().withDayOfMonth(1);

    private final Color dark = new Color(15, 23, 42);
    private final Color green = new Color(34, 197, 94);
    private final Color background = new Color(245, 247, 250);

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("en-IN")
            );

    private JComboBox<CategoryItem> categoryBox;
    private JTextField amountField;
    private DefaultTableModel model;

    public BudgetFrame(int userId, String fullName) {

        this.userId = userId;
        this.fullName = fullName;

        setTitle("Budget Flow - Monthly Budget");
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(background);
        main.setBorder(new EmptyBorder(30, 35, 30, 35));

        // HEADER

        JLabel title = new JLabel("Monthly Budget Management");

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(dark);

        JLabel subtitle = new JLabel(
                "Manage your category-wise spending limits - "
                + currentMonth.getMonth() + " "
                + currentMonth.getYear()
        );

        subtitle.setForeground(Color.GRAY);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // BUDGET FORM

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 20));

        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(10, 15, 10, 15));

        categoryBox = new JComboBox<>();
        categoryBox.setPreferredSize(new Dimension(180, 38));

        amountField = new JTextField();
        amountField.setPreferredSize(new Dimension(150, 38));

        JButton saveButton = new JButton("SET / UPDATE BUDGET");

        saveButton.setBackground(green);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        form.add(new JLabel("Expense Category"));
        form.add(categoryBox);

        form.add(new JLabel("Budget Amount (₹)"));
        form.add(amountField);

        form.add(saveButton);

        // TABLE

        String[] columns = {
                "Category",
                "Budget Amount",
                "Amount Spent",
                "Remaining",
                "Status"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(42);

table.setFont(new Font("Arial", Font.PLAIN, 13));

table.setShowGrid(false);

table.setIntercellSpacing(new Dimension(0, 1));

table.setSelectionMode(
        ListSelectionModel.SINGLE_SELECTION
);

table.setSelectionBackground(
        new Color(220, 252, 231)
);

table.setSelectionForeground(
        new Color(15, 23, 42)
);

table.getTableHeader().setFont(
        new Font("Arial", Font.BOLD, 13)
);

table.getTableHeader().setBackground(
        new Color(15, 23, 42)
);

table.getTableHeader().setForeground(Color.WHITE);

table.getTableHeader().setPreferredSize(
        new Dimension(0, 42)
);

table.getTableHeader().setOpaque(true);

        table.setRowHeight(38);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        table.getTableHeader().setBackground(dark);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        // BUTTONS

        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back to Dashboard");
        refreshButton.setBackground(new Color(34, 197, 94));
refreshButton.setForeground(Color.WHITE);

backButton.setBackground(new Color(226, 232, 240));
backButton.setForeground(new Color(15, 23, 42));

JButton[] buttons = {
        refreshButton,
        backButton
};

for (JButton button : buttons) {

    button.setFocusPainted(false);

    button.setFont(
            new Font("Arial", Font.BOLD, 12)
    );

    button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
    );

    button.setPreferredSize(
            new Dimension(160, 42)
    );
}

        refreshButton.addActionListener(e -> loadBudgets());

        backButton.addActionListener(e -> {

            new DashboardFrame(userId, this.fullName).setVisible(true);
            dispose();

        });

        saveButton.addActionListener(e -> saveBudget());

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setOpaque(false);

        bottom.add(backButton);
        bottom.add(refreshButton);

        // LAYOUT

        JPanel top = new JPanel(new BorderLayout(15, 20));
        top.setOpaque(false);

        top.add(header, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);

        main.add(top, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);

        loadCategories();
        loadBudgets();
    }

    // LOAD EXPENSE CATEGORIES

    private void loadCategories() {

        String sql = """
                SELECT category_id, category_name
                FROM categories
                WHERE category_type = 'EXPENSE'
                ORDER BY category_name
                """;

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                categoryBox.addItem(
                        new CategoryItem(
                                result.getInt("category_id"),
                                result.getString("category_name")
                        )
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Category loading error: " + e.getMessage()
            );
        }
    }

    // SAVE OR UPDATE BUDGET

    private void saveBudget() {

    CategoryItem category =
            (CategoryItem) categoryBox.getSelectedItem();

    // 1. Validate category

    if (category == null) {

        JOptionPane.showMessageDialog(
                this,
                "Please select an expense category."
        );

        return;
    }

    // 2. Validate empty amount

    String rawAmount = amountField.getText().trim();

    if (rawAmount.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Please enter a budget amount."
        );

        amountField.requestFocus();
        return;
    }

    // 3. Validate numeric format

    if (!rawAmount.matches("\\d+(\\.\\d{1,2})?")) {

        JOptionPane.showMessageDialog(
                this,
                "Enter a valid amount with maximum 2 decimal places."
        );

        amountField.requestFocus();
        return;
    }

    try {

        BigDecimal amount = new BigDecimal(rawAmount);

        // 4. Validate positive amount

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Budget amount must be greater than zero."
            );

            return;
        }

        // 5. Validate maximum amount

        if (amount.precision() > 12) {

            JOptionPane.showMessageDialog(
                    this,
                    "Budget amount is too large."
            );

            return;
        }

        amount = amount.setScale(2);

        // 6. Save or update budget

        String sql = """
                INSERT INTO budgets
                (user_id, category_id, budget_month, budget_amount)
                VALUES (?, ?, ?, ?)

                ON DUPLICATE KEY UPDATE
                budget_amount = ?
                """;

        try (
            Connection connection = DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);
            statement.setInt(2, category.id);

            statement.setDate(
                    3,
                    java.sql.Date.valueOf(currentMonth)
            );

            statement.setBigDecimal(4, amount);
            statement.setBigDecimal(5, amount);

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Budget saved successfully!"
            );

            amountField.setText("");

            loadBudgets();
        }

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                this,
                "Please enter a valid budget amount."
        );

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage()
        );
    }
}

    // DISPLAY BUDGET DETAILS

    private void loadBudgets() {

        model.setRowCount(0);

        String sql = """
                SELECT
                    c.category_name,
                    b.budget_amount,

                    COALESCE(SUM(t.amount), 0) AS amount_spent

                FROM budgets b

                JOIN categories c
                ON b.category_id = c.category_id

                LEFT JOIN transactions t
                ON t.user_id = b.user_id
                AND t.category_id = b.category_id
                AND t.transaction_date >= b.budget_month
                AND t.transaction_date < DATE_ADD(
                    b.budget_month, INTERVAL 1 MONTH
                )

                WHERE b.user_id = ?
                AND b.budget_month = ?

                GROUP BY
                    b.budget_id,
                    c.category_name,
                    b.budget_amount

                ORDER BY c.category_name
                """;

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            statement.setDate(
                    2,
                    java.sql.Date.valueOf(currentMonth)
            );

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    String category =
                            result.getString("category_name");

                    BigDecimal budget =
                            result.getBigDecimal("budget_amount");

                    BigDecimal spent =
                            result.getBigDecimal("amount_spent");

                    BigDecimal remaining =
                            budget.subtract(spent);

                    String status = remaining.compareTo(
                            BigDecimal.ZERO
                    ) < 0 ? "OVER BUDGET" : "ON TRACK";

                    model.addRow(new Object[]{
                            category,
                            currency.format(budget),
                            currency.format(spent),
                            currency.format(remaining),
                            status
                    });
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load budgets: " + e.getMessage()
            );
        }
    }

    // CATEGORY OBJECT

    private static class CategoryItem {

        private final int id;
        private final String name;

        CategoryItem(int id, String name) {

            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}