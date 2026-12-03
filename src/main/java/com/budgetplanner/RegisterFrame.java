package com.budgetplanner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Locale;

public class RegisterFrame extends JFrame {

    private final LoginFrame loginFrame;

    private final Color background = new Color(15, 23, 42);
    private final Color green = new Color(34, 197, 94);

    public RegisterFrame(LoginFrame loginFrame) {

        this.loginFrame = loginFrame;

        setTitle("Create Account - Budget Flow");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridLayout(1, 2));

        // LEFT PANEL

        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(background);
        leftPanel.setLayout(
                new BoxLayout(leftPanel, BoxLayout.Y_AXIS)
        );

        leftPanel.setBorder(
                new EmptyBorder(130, 45, 50, 35)
        );

        JLabel logo = new JLabel("BUDGET FLOW");
        logo.setForeground(green);
        logo.setFont(new Font("Arial", Font.BOLD, 28));

        JLabel heading = new JLabel(
                "<html>Start Your<br>Financial Journey.</html>"
        );

        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel description = new JLabel(
                "<html>Create an account and take control<br>"
                + "of your money.</html>"
        );

        description.setForeground(Color.LIGHT_GRAY);
        description.setFont(new Font("Arial", Font.PLAIN, 15));

        leftPanel.add(logo);
        leftPanel.add(Box.createVerticalStrut(60));
        leftPanel.add(heading);
        leftPanel.add(Box.createVerticalStrut(25));
        leftPanel.add(description);

        // RIGHT PANEL

        JPanel rightPanel = new JPanel();

        rightPanel.setBackground(Color.WHITE);

        rightPanel.setLayout(
                new BoxLayout(rightPanel, BoxLayout.Y_AXIS)
        );

        rightPanel.setBorder(
                new EmptyBorder(45, 55, 35, 55)
        );

        JLabel title = new JLabel("Create Account");

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(background);

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();

        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();
        // Modern Registration Input Styling

Font inputFont = new Font("Arial", Font.PLAIN, 14);

JTextField[] inputFields = {
    nameField,
    emailField,
    passwordField,
    confirmField
};

for (JTextField field : inputFields) {

    field.setFont(inputFont);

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

        addField(rightPanel, "Full Name", nameField);
        addField(rightPanel, "Email Address", emailField);
        addField(rightPanel, "Password", passwordField);
        addField(rightPanel, "Confirm Password", confirmField);

        JButton registerButton = new JButton("CREATE ACCOUNT");

        registerButton.setBackground(green);
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        registerButton.setMaximumSize(
                new Dimension(300, 45)
        );

        registerButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
        registerButton.setBorderPainted(false);
registerButton.setOpaque(true);

registerButton.setPreferredSize(
        new Dimension(300, 45)
);



        JButton backButton = new JButton("Back to Login");
        backButton.setCursor(
        new Cursor(Cursor.HAND_CURSOR)
);

backButton.setFocusPainted(false);
backButton.setBorderPainted(false);
backButton.setContentAreaFilled(false);

        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setForeground(new Color(22, 163, 74));

        backButton.addActionListener(e -> {
    this.loginFrame.setVisible(true);
    dispose();
});

        registerButton.addActionListener(e -> {

            String name = nameField.getText().trim();

            String email = emailField.getText()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            char[] password = passwordField.getPassword();
            char[] confirm = confirmField.getPassword();

            if (name.isEmpty() || email.isEmpty()
                    || password.length == 0
                    || confirm.length == 0) {
                        

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill all the fields."
                );

                Arrays.fill(password, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }
            // Validate Full Name

if (name.length() > 100) {

    JOptionPane.showMessageDialog(
            this,
            "Name cannot exceed 100 characters."
    );

    Arrays.fill(password, '\0');
    Arrays.fill(confirm, '\0');
    return;
}

if (email.length() > 100) {

    JOptionPane.showMessageDialog(
            this,
            "Email cannot exceed 100 characters."
    );

    Arrays.fill(password, '\0');
    Arrays.fill(confirm, '\0');
    return;
}

            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid email address."
                );

                Arrays.fill(password, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }

            if (password.length < 8) {

                JOptionPane.showMessageDialog(
                        this,
                        "Password must contain at least 8 characters."
                );

                Arrays.fill(password, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }
            // Validate Password Strength

            if (!isStrongPassword(password)) {

    JOptionPane.showMessageDialog(
            this,
            "Password must contain at least one uppercase letter, "
            + "one lowercase letter and one number."
    );

    Arrays.fill(password, '\0');
    Arrays.fill(confirm, '\0');
    return;
}

            if (!Arrays.equals(password, confirm)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Passwords do not match."
                );

                Arrays.fill(password, '\0');
                Arrays.fill(confirm, '\0');
                return;
            }

            try {

                String hashedPassword =
                        PasswordUtil.hashPassword(password);

                String sql = "INSERT INTO users "
                        + "(full_name, email, password_hash) "
                        + "VALUES (?, ?, ?)";

                try (
                    Connection connection =
                            DBConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(sql)
                ) {

                    statement.setString(1, name);
                    statement.setString(2, email);
                    statement.setString(3, hashedPassword);

                    statement.executeUpdate();

                    JOptionPane.showMessageDialog(
                            this,
                            "Account created successfully!"
                    );

                    this.loginFrame.setVisible(true);
dispose();
                }

            } catch (GeneralSecurityException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Password security error."
                );

            } catch (SQLException ex) {

                if ("23000".equals(ex.getSQLState())) {

                    JOptionPane.showMessageDialog(
                            this,
                            "This email is already registered."
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Database error: " + ex.getMessage()
                    );
                }

            } finally {

                Arrays.fill(password, '\0');
                Arrays.fill(confirm, '\0');
            }
        });

        rightPanel.add(title);
        rightPanel.add(Box.createVerticalStrut(25));
        rightPanel.add(registerButton);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(backButton);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);
    }

    private void addField(
            JPanel panel,
            String labelText,
            JTextField field) {

        JLabel label = new JLabel(labelText);

        label.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        field.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        field.setMaximumSize(
                new Dimension(300, 38)
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(15));
    }
private boolean isStrongPassword(char[] password) {

    boolean hasUppercase = false;
    boolean hasLowercase = false;
    boolean hasDigit = false;

    for (char ch : password) {

        if (Character.isUpperCase(ch)) {
            hasUppercase = true;
        }

        if (Character.isLowerCase(ch)) {
            hasLowercase = true;
        }

        if (Character.isDigit(ch)) {
            hasDigit = true;
        }
    }

    return hasUppercase && hasLowercase && hasDigit;
}

}
