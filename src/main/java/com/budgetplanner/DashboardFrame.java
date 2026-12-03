package com.budgetplanner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;

public class DashboardFrame extends JFrame {

    private final int userId;
    private final String fullName;

    private final Color dark = new Color(15, 23, 42);
    private final Color green = new Color(34, 197, 94);
    private final Color background = new Color(245, 247, 250);

    private final NumberFormat currency =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));

    public DashboardFrame(int userId, String fullName) {

        this.userId = userId;
        this.fullName = fullName;

        setTitle("Budget Flow - Dashboard");
        setSize(1150, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(background);

        // SIDEBAR

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setBackground(dark);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 20, 20));

        JLabel logo = new JLabel("BUDGET FLOW");
        logo.setFont(new Font("Arial", Font.BOLD, 23));
        logo.setForeground(green);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(55));

        addMenu(sidebar, "Dashboard");
        addMenu(sidebar, "Add Income");
        addMenu(sidebar, "Add Expense");
        addMenu(sidebar, "Transactions");
        addMenu(sidebar, "Monthly Budget");
        addMenu(sidebar, "Reports");

        sidebar.add(Box.createVerticalGlue());

        JButton logout = new JButton("Logout");
        logout.setMaximumSize(new Dimension(190, 42));
        logout.setFocusPainted(false);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        sidebar.add(logout);

        // MAIN CONTENT

        JPanel content = new JPanel();
        content.setBackground(background);
        content.setLayout(new BorderLayout(20, 25));
        content.setBorder(new EmptyBorder(35, 35, 35, 35));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Dashboard");

        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(dark);

        JLabel greeting = new JLabel("Welcome, " + this.fullName + "!");

        greeting.setFont(new Font("Arial", Font.PLAIN, 15));
        greeting.setForeground(Color.GRAY);

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(
                new BoxLayout(headingPanel, BoxLayout.Y_AXIS)
        );

        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(8));
        headingPanel.add(greeting);

        header.add(headingPanel, BorderLayout.WEST);

        // DASHBOARD CARDS

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setOpaque(false);

        BigDecimal[] summary = loadSummary();

        cards.add(createCard(
                "TOTAL INCOME",
                currency.format(summary[0]),
                new Color(22, 163, 74)
        ));

        cards.add(createCard(
                "TOTAL EXPENSES",
                currency.format(summary[1]),
                new Color(220, 38, 38)
        ));

        cards.add(createCard(
                "AVAILABLE BALANCE",
                currency.format(summary[2]),
                new Color(37, 99, 235)
        ));

        cards.add(createCard(
                "REMAINING BUDGET",
                currency.format(summary[3]),
                new Color(147, 51, 234)
        ));

        // CENTER CONTENT

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.setOpaque(false);

        JLabel sectionTitle = new JLabel("Recent Activity");

        sectionTitle.setFont(
                new Font("Arial", Font.BOLD, 21)
        );

        JPanel activity = new JPanel(new BorderLayout());

activity.setBackground(Color.WHITE);

activity.setBorder(
        new EmptyBorder(15, 15, 15, 15)
);

String[] columns = {
        "Date",
        "Type",
        "Category",
        "Amount",
        "Description"
};

DefaultTableModel recentModel =
        new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

JTable recentTable = new JTable(recentModel);

recentTable.setRowHeight(35);

recentTable.setFont(
        new Font("Arial", Font.PLAIN, 13)
);

recentTable.getTableHeader().setFont(
        new Font("Arial", Font.BOLD, 12)
);

recentTable.getTableHeader().setBackground(dark);

recentTable.getTableHeader().setForeground(Color.WHITE);

JScrollPane recentScroll = new JScrollPane(recentTable);

activity.add(recentScroll, BorderLayout.CENTER);

loadRecentTransactions(recentModel);

// ADD RECENT ACTIVITY COMPONENTS

center.add(sectionTitle, BorderLayout.NORTH);
center.add(activity, BorderLayout.CENTER);

// CREATE TOP SECTION

JPanel top = new JPanel(new BorderLayout(15, 25));
top.setOpaque(false);

top.add(header, BorderLayout.NORTH);
top.add(cards, BorderLayout.CENTER);

// ADD COMPONENTS TO MAIN CONTENT

content.add(top, BorderLayout.NORTH);
content.add(center, BorderLayout.CENTER);

// ADD SIDEBAR AND CONTENT TO ROOT

root.add(sidebar, BorderLayout.WEST);
root.add(content, BorderLayout.CENTER);

        add(root);
    }

    private void addMenu(JPanel sidebar, String name) {

    JButton button = new JButton(name);

    button.setAlignmentX(Component.LEFT_ALIGNMENT);
    button.setMaximumSize(new Dimension(190, 43));
    button.setBackground(dark);
    button.setForeground(Color.WHITE);
    button.setBorderPainted(false);
    button.setFocusPainted(false);
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setFont(new Font("Arial", Font.PLAIN, 14));

button.addMouseListener(new java.awt.event.MouseAdapter() {

    @Override
    public void mouseEntered(java.awt.event.MouseEvent e) {
        button.setBackground(new Color(30, 41, 59));
    }

    @Override
    public void mouseExited(java.awt.event.MouseEvent e) {
        button.setBackground(dark);
    }
});

    if (name.equals("Add Income")) {

        button.addActionListener(e -> {

            new TransactionFrame(
                    userId,
                    fullName,
                    "INCOME"
            ).setVisible(true);

            dispose();
        });

    } else if (name.equals("Add Expense")) {

        button.addActionListener(e -> {

            new TransactionFrame(
                    userId,
                    fullName,
                    "EXPENSE"
            ).setVisible(true);

            dispose();
        });

    } else if (name.equals("Transactions")) {

    button.addActionListener(e -> {

        new TransactionHistoryFrame(
                userId,
                fullName
        ).setVisible(true);

        dispose();
    });

    } else if (name.equals("Monthly Budget")) {

    button.addActionListener(e -> {

        new BudgetFrame(
                userId,
                fullName
        ).setVisible(true);

        dispose();
    });

    } else if (name.equals("Reports")) {

    button.addActionListener(e -> {

        new ReportsFrame(
                userId,
                fullName
        ).setVisible(true);

        dispose();
    });

} else if (!name.equals("Dashboard")) {

    button.addActionListener(e ->
            JOptionPane.showMessageDialog(
                    this,
                    name + " feature is coming next!"
            )
    );
}

    sidebar.add(button);
    sidebar.add(Box.createVerticalStrut(10));
}

    private JPanel createCard(
            String heading,
            String amount,
            Color accent
    ) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(
    BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(
            new Color(226, 232, 240)
        ),
        new EmptyBorder(22, 17, 22, 12)
    )
);

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Arial", Font.BOLD, 11));
        title.setForeground(Color.GRAY);

        JLabel value = new JLabel(amount);
        value.setFont(new Font("Arial", Font.BOLD, 19));
        value.setForeground(accent);

        card.add(title);
        card.add(Box.createVerticalStrut(20));
        card.add(value);

        return card;
    }

private void loadRecentTransactions(DefaultTableModel model) {

    String sql = """
            SELECT
                t.transaction_date,
                c.category_type,
                c.category_name,
                t.amount,
                t.description

            FROM transactions t

            JOIN categories c
            ON t.category_id = c.category_id

            WHERE t.user_id = ?

            ORDER BY t.transaction_date DESC,
                     t.transaction_id DESC

            LIMIT 5
            """;

    try (
        Connection connection = DBConnection.getConnection();

        PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setInt(1, userId);

        try (ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                model.addRow(new Object[]{

                        result.getDate("transaction_date"),

                        result.getString("category_type"),

                        result.getString("category_name"),

                        currency.format(
                                result.getBigDecimal("amount")
                        ),

                        result.getString("description")
                });
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Unable to load recent transactions: "
                        + e.getMessage()
        );
    }
}
    private BigDecimal[] loadSummary() {

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        BigDecimal budget = BigDecimal.ZERO;

        String sql = """
                SELECT
                    COALESCE(SUM(
                        CASE WHEN c.category_type = 'INCOME'
                        THEN t.amount ELSE 0 END
                    ), 0) AS total_income,

                    COALESCE(SUM(
                        CASE WHEN c.category_type = 'EXPENSE'
                        THEN t.amount ELSE 0 END
                    ), 0) AS total_expenses

                FROM transactions t
                JOIN categories c
                ON t.category_id = c.category_id

                WHERE t.user_id = ?
                AND MONTH(t.transaction_date) = MONTH(CURRENT_DATE())
                AND YEAR(t.transaction_date) = YEAR(CURRENT_DATE())
                """;

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    income = result.getBigDecimal("total_income");
                    expenses = result.getBigDecimal("total_expenses");
                }
            }

            String budgetSQL = """
                    SELECT COALESCE(SUM(budget_amount), 0)
                    FROM budgets
                    WHERE user_id = ?
                    AND MONTH(budget_month) = MONTH(CURRENT_DATE())
                    AND YEAR(budget_month) = YEAR(CURRENT_DATE())
                    """;

            try (
                PreparedStatement budgetStatement =
                        connection.prepareStatement(budgetSQL)
            ) {

                budgetStatement.setInt(1, userId);

                try (ResultSet result =
                             budgetStatement.executeQuery()) {

                    if (result.next()) {
                        budget = result.getBigDecimal(1);
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Dashboard database error: " + e.getMessage()
            );
        }

        BigDecimal balance = income.subtract(expenses);

        BigDecimal remainingBudget = budget.subtract(expenses);

        return new BigDecimal[]{
                income,
                expenses,
                balance,
                remainingBudget
        };
    }
}