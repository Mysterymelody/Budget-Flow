package com.budgetplanner;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransactionHistoryFrame extends JFrame {

    private final int userId;
    private final String fullName;

    private DefaultTableModel model;

    private JTable table;

    private final Color dark = new Color(15, 23, 42);
    private final Color background = new Color(245, 247, 250);

    public TransactionHistoryFrame(int userId, String fullName) {

        this.userId = userId;
        this.fullName = fullName;

        setTitle("Budget Flow - Transaction History");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(background);
        main.setBorder(new EmptyBorder(30, 35, 30, 35));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Transaction History");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(dark);

        JLabel subtitle = new JLabel(
                "View all your income and expenses"
        );

        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(8));
        heading.add(subtitle);

        header.add(heading, BorderLayout.WEST);

        // TABLE

        String[] columns = {
                "ID",
                "Type",
                "Category",
                "Amount",
                "Description",
                "Date"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFillsViewportHeight(true);
table.setRowHeight(40);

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


        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        table.getTableHeader().setBackground(dark);
        table.getTableHeader().setForeground(Color.WHITE);

        table.setSelectionBackground(
                new Color(220, 252, 231)
        );

        table.setSelectionForeground(dark);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
        BorderFactory.createLineBorder(
                new Color(226, 232, 240)
        )
);

        // BUTTONS

        JButton editButton = new JButton("Edit Selected");
JButton deleteButton = new JButton("Delete Selected");
JButton refreshButton = new JButton("Refresh");
JButton backButton = new JButton("Back to Dashboard");
editButton.setBackground(new Color(37, 99, 235));
editButton.setForeground(Color.WHITE);

deleteButton.setBackground(new Color(220, 38, 38));
deleteButton.setForeground(Color.WHITE);

refreshButton.setBackground(new Color(34, 197, 94));
refreshButton.setForeground(Color.WHITE);

backButton.setBackground(new Color(226, 232, 240));
backButton.setForeground(new Color(15, 23, 42));

JButton[] actionButtons = {
        editButton,
        deleteButton,
        refreshButton,
        backButton
};

for (JButton button : actionButtons) {

    button.setFocusPainted(false);

    button.setFont(
            new Font("Arial", Font.BOLD, 12)
    );

    button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
    );

    button.setPreferredSize(
            new Dimension(145, 40)
    );
}

editButton.addActionListener(e -> editSelectedTransaction());

deleteButton.addActionListener(e -> deleteSelectedTransaction());

refreshButton.addActionListener(e -> loadTransactions());

backButton.addActionListener(e -> {
    new DashboardFrame(userId, this.fullName).setVisible(true);
    dispose();
});

JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

buttons.setOpaque(false);

buttons.add(backButton);
buttons.add(refreshButton);
buttons.add(editButton);
buttons.add(deleteButton);;

        main.add(header, BorderLayout.NORTH);
        main.add(scrollPane, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);

        loadTransactions();
    }

    private void loadTransactions() {

        model.setRowCount(0);

        String sql = """
                SELECT
                    t.transaction_id,
                    c.category_type,
                    c.category_name,
                    t.amount,
                    t.description,
                    t.transaction_date

                FROM transactions t

                JOIN categories c
                ON t.category_id = c.category_id

                WHERE t.user_id = ?

                ORDER BY t.transaction_date DESC,
                         t.transaction_id DESC
                """;

        try (
            Connection connection = DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    int id = result.getInt("transaction_id");

                    String type =
                            result.getString("category_type");

                    String category =
                            result.getString("category_name");

                    BigDecimal amount =
                            result.getBigDecimal("amount");

                    String description =
                            result.getString("description");

                    String date =
                            result.getDate("transaction_date").toString();

                    String formattedAmount =
                            "₹" + amount.toPlainString();

                    model.addRow(new Object[]{
                            id,
                            type,
                            category,
                            formattedAmount,
                            description,
                            date
                    });
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load transactions: " + e.getMessage()
            );
        }
    }
    private void editSelectedTransaction() {

    int selectedRow = table.getSelectedRow();

    if (selectedRow == -1) {

        JOptionPane.showMessageDialog(
                this,
                "Please select a transaction to edit."
        );

        return;
    }

    int row = table.convertRowIndexToModel(selectedRow);

    int transactionId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
    );

    String amount = model.getValueAt(row, 3)
            .toString()
            .replace("₹", "")
            .trim();

    String description = model.getValueAt(row, 4) == null
            ? ""
            : model.getValueAt(row, 4).toString();

    String date = model.getValueAt(row, 5).toString();

    JTextField amountField = new JTextField(amount);
    JTextField descriptionField = new JTextField(description);
    JTextField dateField = new JTextField(date);

    JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));

    panel.add(new JLabel("Amount (₹):"));
    panel.add(amountField);

    panel.add(new JLabel("Description:"));
    panel.add(descriptionField);

    panel.add(new JLabel("Date (YYYY-MM-DD):"));
    panel.add(dateField);

    int choice = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Edit Transaction",
            JOptionPane.OK_CANCEL_OPTION
    );

    if (choice != JOptionPane.OK_OPTION) {
        return;
    }

    // 1. Validate amount

    String rawAmount = amountField.getText().trim();

    if (!rawAmount.matches("\\d+(\\.\\d{1,2})?")) {

        JOptionPane.showMessageDialog(
                this,
                "Enter a valid positive amount with maximum 2 decimal places."
        );

        return;
    }

    BigDecimal newAmount;

    try {

        newAmount = new BigDecimal(rawAmount);

        if (newAmount.compareTo(BigDecimal.ZERO) <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Amount must be greater than zero."
            );

            return;
        }

        if (newAmount.compareTo(
                new BigDecimal("9999999999.99")) > 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Amount is too large."
            );

            return;
        }

        newAmount = newAmount.setScale(2);

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                this,
                "Please enter a valid amount."
        );

        return;
    }

    // 2. Validate date

    String rawDate = dateField.getText().trim();

    java.sql.Date newDate;

    try {

        newDate = java.sql.Date.valueOf(
                java.time.LocalDate.parse(rawDate)
        );

    } catch (java.time.format.DateTimeParseException e) {

        JOptionPane.showMessageDialog(
                this,
                "Invalid date! Use YYYY-MM-DD format."
        );

        return;
    }

    // 3. Validate description

    String newDescription = descriptionField.getText().trim();

    if (newDescription.length() > 255) {

        JOptionPane.showMessageDialog(
                this,
                "Description cannot exceed 255 characters."
        );

        return;
    }

    // 4. Update database

    String sql = """
            UPDATE transactions
            SET amount = ?,
                description = ?,
                transaction_date = ?
            WHERE transaction_id = ?
            AND user_id = ?
            """;

    try (
        Connection connection = DBConnection.getConnection();

        PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setBigDecimal(1, newAmount);
        statement.setString(2, newDescription);
        statement.setDate(3, newDate);
        statement.setInt(4, transactionId);
        statement.setInt(5, userId);

        int updated = statement.executeUpdate();

        if (updated > 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Transaction updated successfully!"
            );

            loadTransactions();
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage()
        );
    }
}
private void deleteSelectedTransaction() {

    int selectedRow = table.getSelectedRow();

    if (selectedRow == -1) {

        JOptionPane.showMessageDialog(
                this,
                "Please select a transaction to delete."
        );

        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this transaction?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    int row = table.convertRowIndexToModel(selectedRow);

    int transactionId = Integer.parseInt(
            model.getValueAt(row, 0).toString()
    );

    String sql = """
            DELETE FROM transactions
            WHERE transaction_id = ?
            AND user_id = ?
            """;

    try (
        Connection connection = DBConnection.getConnection();
        PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setInt(1, transactionId);
        statement.setInt(2, userId);

        int deleted = statement.executeUpdate();

        if (deleted > 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Transaction deleted successfully!"
            );

            loadTransactions();
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage()
        );
    }
}
}