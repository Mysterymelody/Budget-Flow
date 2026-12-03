package com.budgetplanner;

import java.math.RoundingMode;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class TransactionFrame extends JFrame {

    private final int userId;
    private final String fullName;
    private final String transactionType;

    private final Color dark = new Color(15, 23, 42);
    private final Color green = new Color(34, 197, 94);

    private JComboBox<CategoryItem> categoryBox;
    private JTextField amountField;
    private JTextField dateField;
    private JTextField descriptionField;

    public TransactionFrame(
            int userId,
            String fullName,
            String transactionType) {

        this.userId = userId;
        this.fullName = fullName;
        this.transactionType = transactionType;

        setTitle("Budget Flow - Add " + transactionType);
        setSize(650, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(245, 247, 250));
        main.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel(
                "Add " + transactionType
        );

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(dark);

        JLabel subtitle = new JLabel(
                "Enter your transaction details"
        );

        subtitle.setForeground(Color.GRAY);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        JPanel form = new JPanel(new GridLayout(4, 2, 15, 20));
        form.setBackground(Color.WHITE);
        form.setBorder(
        BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(226, 232, 240)
                ),
                new EmptyBorder(30, 25, 30, 25)
        )
);
        form.setBorder(new EmptyBorder(30, 25, 30, 25));

        categoryBox = new JComboBox<>();

        amountField = new JTextField();

        dateField = new JTextField(
                LocalDate.now().toString()
        );

        descriptionField = new JTextField();
        // Modern Input Field Styling

Font inputFont = new Font("Arial", Font.PLAIN, 14);

categoryBox.setFont(inputFont);
amountField.setFont(inputFont);
dateField.setFont(inputFont);
descriptionField.setFont(inputFont);

categoryBox.setBackground(Color.WHITE);

categoryBox.setBorder(
        BorderFactory.createLineBorder(
                new Color(203, 213, 225)
        )
);

JTextField[] fields = {
        amountField,
        dateField,
        descriptionField
};

for (JTextField field : fields) {

    field.setBackground(Color.WHITE);

    field.setBorder(
            BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(203, 213, 225)
                    ),
                    BorderFactory.createEmptyBorder(
                            8, 10, 8, 10
                    )
            )
    );
}

        addFormField(form, "Category", categoryBox);
        addFormField(form, "Amount (INR)", amountField);
        addFormField(form, "Date (YYYY-MM-DD)", dateField);
        addFormField(form, "Description", descriptionField);

        loadCategories();

        JButton saveButton = new JButton("SAVE TRANSACTION");

        saveButton.setBackground(green);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setFocusPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton backButton = new JButton("Back to Dashboard");
        saveButton.setBackground(new Color(34, 197, 94));
saveButton.setForeground(Color.WHITE);

saveButton.setFont(
        new Font("Arial", Font.BOLD, 13)
);

saveButton.setPreferredSize(
        new Dimension(190, 42)
);

saveButton.setFocusPainted(false);

backButton.setBackground(new Color(226, 232, 240));
backButton.setForeground(new Color(15, 23, 42));

backButton.setFont(
        new Font("Arial", Font.BOLD, 12)
);

backButton.setPreferredSize(
        new Dimension(160, 42)
);

backButton.setFocusPainted(false);

saveButton.setCursor(
        new Cursor(Cursor.HAND_CURSOR)
);

backButton.setCursor(
        new Cursor(Cursor.HAND_CURSOR)
);

        backButton.setFocusPainted(false);

        saveButton.addActionListener(e -> saveTransaction());

        backButton.addActionListener(e -> openDashboard());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        buttons.add(backButton);
        buttons.add(saveButton);

        main.add(header, BorderLayout.NORTH);
        main.add(form, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main);
    }

    private void addFormField(
            JPanel panel,
            String label,
            JComponent field) {

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        field.setPreferredSize(new Dimension(250, 38));

        panel.add(fieldLabel);
        panel.add(field);
    }

    private void loadCategories() {

        String sql = """
                SELECT category_id, category_name
                FROM categories
                WHERE category_type = ?
                ORDER BY category_name
                """;

        try (
            Connection connection = DBConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, transactionType);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    categoryBox.addItem(
                            new CategoryItem(
                                    result.getInt("category_id"),
                                    result.getString("category_name")
                            )
                    );
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load categories: " + e.getMessage()
            );
        }
    }

   private void saveTransaction() {

    CategoryItem category =
            (CategoryItem) categoryBox.getSelectedItem();

    if (category == null) {
        JOptionPane.showMessageDialog(
                this,
                "Please select a category."
        );
        return;
    }

    String rawAmount = amountField.getText().trim();
    String rawDate = dateField.getText().trim();
    String description = descriptionField.getText().trim();

    // 1. Check empty amount

    if (rawAmount.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Please enter an amount."
        );
        amountField.requestFocus();
        return;
    }

    // 2. Validate amount

    BigDecimal amount;

    try {

        amount = new BigDecimal(rawAmount)
                .setScale(2, RoundingMode.UNNECESSARY);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Amount must be greater than zero."
            );

            return;
        }

        if (amount.precision() > 12) {

            JOptionPane.showMessageDialog(
                    this,
                    "Amount is too large. Maximum allowed is 9999999999.99."
            );

            return;
        }

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                this,
                "Please enter a valid numeric amount."
        );

        return;

    } catch (ArithmeticException e) {

        JOptionPane.showMessageDialog(
                this,
                "Amount can contain a maximum of 2 decimal places."
        );

        return;
    }

    // 3. Validate date

    if (rawDate.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Please enter a transaction date."
        );

        return;
    }

    LocalDate transactionDate;

    try {

        transactionDate = LocalDate.parse(rawDate);

    } catch (java.time.format.DateTimeParseException e) {

        JOptionPane.showMessageDialog(
                this,
                "Invalid date! Use YYYY-MM-DD format."
        );

        return;
    }

    // 4. Validate description

    if (description.length() > 255) {

        JOptionPane.showMessageDialog(
                this,
                "Description cannot exceed 255 characters."
        );

        return;
    }

    // 5. Save transaction into MySQL

    String sql = """
            INSERT INTO transactions
            (user_id, category_id, amount,
             description, transaction_date)
            VALUES (?, ?, ?, ?, ?)
            """;

    try (
        Connection connection = DBConnection.getConnection();

        PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setInt(1, userId);
        statement.setInt(2, category.id);
        statement.setBigDecimal(3, amount);
        statement.setString(4, description);

        statement.setDate(
                5,
                java.sql.Date.valueOf(transactionDate)
        );

        statement.executeUpdate();

        JOptionPane.showMessageDialog(
                this,
                transactionType + " added successfully!"
        );

        openDashboard();

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage()
        );
    }
}

    private void openDashboard() {

        new DashboardFrame(userId, fullName).setVisible(true);

        dispose();
    }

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