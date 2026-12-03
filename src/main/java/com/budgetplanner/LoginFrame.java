package com.budgetplanner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Locale;

public class LoginFrame extends JFrame {

    private final Color background = new Color(15, 23, 42);
    private final Color green = new Color(34, 197, 94);
    private final Color white = Color.WHITE;

    public LoginFrame() {

        setTitle("Personal Budget Planner");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT PANEL
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(background);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(100, 45, 50, 35));

        JLabel logo = new JLabel("BUDGET FLOW");
        logo.setForeground(green);
        logo.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel heading = new JLabel(
                "<html>Manage Your<br>Money Better.</html>"
        );
        heading.setForeground(white);
        heading.setFont(new Font("Arial", Font.BOLD, 32));

        JLabel description = new JLabel(
                "<html>Track expenses, manage budgets<br>"
                + "and achieve your financial goals.</html>"
        );
        description.setForeground(new Color(190, 200, 215));
        description.setFont(new Font("Arial", Font.PLAIN, 15));

        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(70));
        leftPanel.add(heading);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(description);

        // RIGHT PANEL
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(white);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(new EmptyBorder(75, 55, 50, 55));

        JLabel title = new JLabel("Welcome Back!");
        title.setFont(new Font("Arial", Font.BOLD, 29));
        title.setForeground(background);

        JLabel subtitle = new JLabel("Sign in to your account");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JTextField emailField = new JTextField();
        emailField.setMaximumSize(new Dimension(300, 42));
        emailField.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(300, 42));
        // Modern Input Styling

Font inputFont = new Font("Arial", Font.PLAIN, 14);

emailField.setFont(inputFont);
passwordField.setFont(inputFont);

emailField.setBorder(
    BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(
            new Color(203, 213, 225)
        ),
        BorderFactory.createEmptyBorder(8, 10, 8, 10)
    )
);

passwordField.setBorder(
    BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(
            new Color(203, 213, 225)
        ),
        BorderFactory.createEmptyBorder(8, 10, 8, 10)
    )
);

        JButton loginButton = new JButton("SIGN IN");
        loginButton.setBackground(green);
        loginButton.setForeground(white);
        loginButton.setFocusPainted(false);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setMaximumSize(new Dimension(300, 45));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.setBorderPainted(false);
loginButton.setOpaque(true);
loginButton.setPreferredSize(new Dimension(300, 45));

        JButton registerButton = new JButton("Create an account");
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setForeground(new Color(22, 163, 74));
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Temporary button actions; database authentication comes next.
        loginButton.addActionListener(e -> {

    String email = emailField.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

    char[] password = passwordField.getPassword();

    if (email.isEmpty() || password.length == 0) {
        JOptionPane.showMessageDialog(
                this,
                "Please enter email and password."
        );
        Arrays.fill(password, '\0');
        return;
    }
    // Validate Email Length

if (email.length() > 100) {

    JOptionPane.showMessageDialog(
            this,
            "Email cannot exceed 100 characters."
    );

    Arrays.fill(password, '\0');
    return;
}

// Validate Email Format

if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

    JOptionPane.showMessageDialog(
            this,
            "Please enter a valid email address."
    );

    Arrays.fill(password, '\0');
    return;
}

    String sql = "SELECT user_id, full_name, password_hash "
            + "FROM users WHERE email = ?";

    try (
        Connection connection = DBConnection.getConnection();
        PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setString(1, email);

        try (ResultSet result = statement.executeQuery()) {

            if (result.next()) {

                String storedHash =
                        result.getString("password_hash");

                boolean valid =
                        PasswordUtil.verifyPassword(
                                password, storedHash
                        );

                if (valid) {

    int loggedInUserId =
            result.getInt("user_id");

    String name =
            result.getString("full_name");

    new DashboardFrame(
            loggedInUserId,
            name
    ).setVisible(true);

    dispose();

} else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Incorrect email or password."
                    );
                }

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Incorrect email or password."
                );
            }
        }

    } catch (SQLException | GeneralSecurityException ex) {

        ex.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Login error: " + ex.getMessage()
        );

    } finally {

        Arrays.fill(password, '\0');
    }
});

        registerButton.addActionListener(e -> {
    this.setVisible(false);
    new RegisterFrame(this).setVisible(true);
});

        rightPanel.add(title);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(subtitle);

        rightPanel.add(Box.createVerticalStrut(40));
        rightPanel.add(emailLabel);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(emailField);

        rightPanel.add(Box.createVerticalStrut(22));
        rightPanel.add(passwordLabel);
        rightPanel.add(Box.createVerticalStrut(8));
        rightPanel.add(passwordField);

        rightPanel.add(Box.createVerticalStrut(30));
        rightPanel.add(loginButton);

        rightPanel.add(Box.createVerticalStrut(15));
        rightPanel.add(registerButton);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);
    }
}