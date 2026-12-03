package com.budgetplanner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportsFrame extends JFrame {

    private final int userId;
    private final String fullName;

    private final YearMonth month = YearMonth.now();

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("en-IN")
            );

    private final Color dark = new Color(15, 23, 42);
    private final Color green = new Color(34, 197, 94);
    private final Color background = new Color(245, 247, 250);

    private JLabel incomeValue;
    private JLabel expenseValue;
    private JLabel savingsValue;

    private BarChartPanel barChart;
    private ExpensePieChartPanel pieChart;

    public ReportsFrame(int userId, String fullName) {

        this.userId = userId;
        this.fullName = fullName;

        setTitle("Budget Flow - Reports & Analytics");
        setSize(1150, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(20, 20));

        root.setBackground(background);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        // HEADER

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Reports & Analytics");

        title.setFont(new Font("Arial", Font.BOLD, 29));
        title.setForeground(dark);

        JLabel subtitle = new JLabel(
                "Financial overview for " + fullName
                        + " | " + month.getMonth() + " "
                        + month.getYear()
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // SUMMARY CARDS

        incomeValue = new JLabel("₹0");
        expenseValue = new JLabel("₹0");
        savingsValue = new JLabel("₹0");

        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);

        cards.add(createCard(
                "TOTAL INCOME",
                incomeValue,
                new Color(22, 163, 74)
        ));

        cards.add(createCard(
                "TOTAL EXPENSES",
                expenseValue,
                new Color(220, 38, 38)
        ));

        cards.add(createCard(
                "TOTAL SAVINGS",
                savingsValue,
                new Color(37, 99, 235)
        ));

        // CHARTS

        barChart = new BarChartPanel();
        pieChart = new ExpensePieChartPanel();

        JPanel charts = new JPanel(new GridLayout(1, 2, 18, 0));
        charts.setOpaque(false);

        charts.add(barChart);
        charts.add(pieChart);

        // CENTER

        JPanel center = new JPanel(new BorderLayout(20, 20));
        center.setOpaque(false);

        center.add(cards, BorderLayout.NORTH);
        center.add(charts, BorderLayout.CENTER);

        // BUTTONS

        JButton refreshButton = new JButton("Refresh Reports");
        JButton backButton = new JButton("Back to Dashboard");
        refreshButton.setFont(
        new Font("Arial", Font.BOLD, 12)
);

backButton.setFont(
        new Font("Arial", Font.BOLD, 12)
);

refreshButton.setPreferredSize(
        new Dimension(160, 42)
);

backButton.setPreferredSize(
        new Dimension(170, 42)
);

refreshButton.setBorderPainted(false);
backButton.setFocusPainted(false);

refreshButton.setCursor(
        new Cursor(Cursor.HAND_CURSOR)
);

backButton.setCursor(
        new Cursor(Cursor.HAND_CURSOR)
);

        refreshButton.setBackground(green);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);

        backButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> loadReports());

        backButton.addActionListener(e -> {

            new DashboardFrame(
                    userId,
                    this.fullName
            ).setVisible(true);

            dispose();
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);

        footer.add(backButton);
        footer.add(refreshButton);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        add(root);

        loadReports();
    }

    // SUMMARY CARD

    private JPanel createCard(
            String heading,
            JLabel value,
            Color accent) {

        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(
    BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(
            new Color(226, 232, 240)
        ),
        new EmptyBorder(22, 22, 22, 22)
    )
);

        JLabel label = new JLabel(heading);

        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(Color.GRAY);

        value.setFont(new Font("Arial", Font.BOLD, 25));
        value.setForeground(accent);

        card.add(label);
        card.add(Box.createVerticalStrut(18));
        card.add(value);

        return card;
    }

    // LOAD REPORT DATA

    private void loadReports() {

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;

        List<CategoryExpense> categoryData = new ArrayList<>();

        String summarySQL = """
                SELECT

                    COALESCE(SUM(
                        CASE
                            WHEN c.category_type = 'INCOME'
                            THEN t.amount
                            ELSE 0
                        END
                    ), 0) AS total_income,

                    COALESCE(SUM(
                        CASE
                            WHEN c.category_type = 'EXPENSE'
                            THEN t.amount
                            ELSE 0
                        END
                    ), 0) AS total_expenses

                FROM transactions t

                JOIN categories c
                ON t.category_id = c.category_id

                WHERE t.user_id = ?
                AND t.transaction_date >= ?
                AND t.transaction_date < ?
                """;

        String categorySQL = """
                SELECT
                    c.category_name,
                    SUM(t.amount) AS total_amount

                FROM transactions t

                JOIN categories c
                ON t.category_id = c.category_id

                WHERE t.user_id = ?
                AND c.category_type = 'EXPENSE'
                AND t.transaction_date >= ?
                AND t.transaction_date < ?

                GROUP BY c.category_id, c.category_name

                ORDER BY total_amount DESC
                """;

        try (
            Connection connection = DBConnection.getConnection()
        ) {

            // SUMMARY QUERY

            try (
                PreparedStatement statement =
                        connection.prepareStatement(summarySQL)
            ) {

                statement.setInt(1, userId);

                statement.setDate(
                        2,
                        java.sql.Date.valueOf(month.atDay(1))
                );

                statement.setDate(
                        3,
                        java.sql.Date.valueOf(month.plusMonths(1).atDay(1))
                );

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        income = result.getBigDecimal("total_income");

                        expenses = result.getBigDecimal("total_expenses");
                    }
                }
            }

            // CATEGORY QUERY

            try (
                PreparedStatement statement =
                        connection.prepareStatement(categorySQL)
            ) {

                statement.setInt(1, userId);

                statement.setDate(
                        2,
                        java.sql.Date.valueOf(month.atDay(1))
                );

                statement.setDate(
                        3,
                        java.sql.Date.valueOf(month.plusMonths(1).atDay(1))
                );

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        categoryData.add(
                                new CategoryExpense(
                                        result.getString("category_name"),
                                        result.getBigDecimal("total_amount")
                                )
                        );
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Reports loading error: " + e.getMessage()
            );

            return;
        }

        // UPDATE SUMMARY

        BigDecimal savings = income.subtract(expenses);

        incomeValue.setText(currency.format(income));
        expenseValue.setText(currency.format(expenses));
        savingsValue.setText(currency.format(savings));

        // UPDATE CHARTS

        barChart.setValues(income, expenses);
        pieChart.setData(categoryData);
    }

    // CATEGORY DATA

    private static class CategoryExpense {

        private final String name;
        private final BigDecimal amount;

        CategoryExpense(String name, BigDecimal amount) {

            this.name = name;
            this.amount = amount;
        }
    }

    // BAR CHART

    private static class BarChartPanel extends JPanel {

        private BigDecimal income = BigDecimal.ZERO;
        private BigDecimal expenses = BigDecimal.ZERO;

        private final Color green = new Color(34, 197, 94);
        private final Color red = new Color(239, 68, 68);

        BarChartPanel() {

          setBackground(Color.WHITE);

setBorder(
    BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(
            new Color(226, 232, 240)
        ),
        new EmptyBorder(15, 15, 15, 15)
    )
);
        }

        void setValues(
                BigDecimal income,
                BigDecimal expenses) {

            this.income = income;
            this.expenses = expenses;

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("Arial", Font.BOLD, 18));

            g2.drawString("Income vs Expenses", 20, 30);

            int baseY = height - 65;
            int topY = 85;

            int chartHeight = baseY - topY;

            double max = Math.max(
                    income.doubleValue(),
                    expenses.doubleValue()
            );

            if (max <= 0) {
                max = 1;
            }

            double scale = max * 1.2;

            // GRID

            g2.setColor(new Color(220, 226, 235));

            for (int i = 0; i <= 4; i++) {

                int y = baseY - (i * chartHeight / 4);

                g2.drawLine(45, y, width - 25, y);
            }

            // BAR WIDTH

            int barWidth = Math.min(90, Math.max(35, width / 7));

            int height1 = (int) (
                    income.doubleValue() / scale * chartHeight
            );

            int height2 = (int) (
                    expenses.doubleValue() / scale * chartHeight
            );

            int x1 = width / 2 - barWidth - 25;
            int x2 = width / 2 + 25;

            // INCOME BAR

            g2.setColor(green);

            g2.fillRoundRect(
                    x1,
                    baseY - height1,
                    barWidth,
                    Math.max(height1, 2),
                    12,
                    12
            );

            // EXPENSE BAR

            g2.setColor(red);

            g2.fillRoundRect(
                    x2,
                    baseY - height2,
                    barWidth,
                    Math.max(height2, 2),
                    12,
                    12
            );

            // LABELS

            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("Arial", Font.BOLD, 12));

            g2.drawString("Income", x1, baseY + 25);
            g2.drawString("Expenses", x2, baseY + 25);

            g2.setFont(new Font("Arial", Font.PLAIN, 11));

            g2.drawString(
                    currencyText(income),
                    x1 - 5,
                    Math.max(topY - 8, baseY - height1 - 10)
            );

            g2.drawString(
                    currencyText(expenses),
                    x2 - 5,
                    Math.max(topY - 8, baseY - height2 - 10)
            );

            g2.dispose();
        }

        private String currencyText(BigDecimal value) {

            return "₹" + value.toPlainString();
        }
    }

    // PIE CHART

    private static class ExpensePieChartPanel extends JPanel {

        private List<CategoryExpense> data = new ArrayList<>();

        private final Color[] colors = {
                new Color(34, 197, 94),
                new Color(59, 130, 246),
                new Color(239, 68, 68),
                new Color(245, 158, 11),
                new Color(168, 85, 247),
                new Color(20, 184, 166),
                new Color(236, 72, 153),
                new Color(100, 116, 139)
        };

        ExpensePieChartPanel() {

            setBackground(Color.WHITE);

            setBorder(
                    new EmptyBorder(15, 15, 15, 15)
            );
        }

        void setData(List<CategoryExpense> data) {

            this.data = new ArrayList<>(data);

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();

            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("Arial", Font.BOLD, 18));

            g2.drawString("Category-wise Expenses", 20, 30);

            if (data.isEmpty()) {

                g2.setColor(Color.GRAY);

                g2.setFont(new Font("Arial", Font.PLAIN, 14));

                g2.drawString(
                        "No expense data for this month.",
                        25,
                        100
                );

                g2.dispose();
                return;
            }

            BigDecimal total = BigDecimal.ZERO;

            for (CategoryExpense item : data) {

                total = total.add(item.amount);
            }

            int diameter = Math.min(
                    190,
                    Math.min(getHeight() - 100, width / 2)
            );

            int x = 25;
            int y = 75;

            int startAngle = 0;

            double cumulative = 0;

            for (int i = 0; i < data.size(); i++) {

                CategoryExpense item = data.get(i);

                cumulative += item.amount.doubleValue();

                int endAngle = (int) Math.round(
                        cumulative / total.doubleValue() * 360
                );

                int arcAngle = endAngle - startAngle;

                g2.setColor(colors[i % colors.length]);

                g2.fillArc(
                        x,
                        y,
                        diameter,
                        diameter,
                        startAngle,
                        arcAngle
                );

                startAngle = endAngle;
            }

            // LEGEND

            int legendX = x + diameter + 18;
            int legendY = 90;

            g2.setFont(new Font("Arial", Font.PLAIN, 11));

            for (int i = 0; i < data.size(); i++) {

                CategoryExpense item = data.get(i);

                int currentY = legendY + i * 32;

                g2.setColor(colors[i % colors.length]);

                g2.fillRect(
                        legendX,
                        currentY - 10,
                        12,
                        12
                );

                g2.setColor(Color.DARK_GRAY);

                String text = item.name
                        + " - ₹"
                        + item.amount.toPlainString();

                if (text.length() > 24) {
                    text = text.substring(0, 21) + "...";
                }

                g2.drawString(
                        text,
                        legendX + 18,
                        currentY
                );
            }

            g2.dispose();
        }
    }
}