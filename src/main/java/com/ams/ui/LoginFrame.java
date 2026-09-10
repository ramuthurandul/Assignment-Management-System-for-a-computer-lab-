package com.ams.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.ams.service.AuthService;
import com.ams.ui.admin.AdminDashboard;
import com.ams.ui.common.UIStyle;
import com.ams.ui.student.StudentDashboard;
import com.ams.ui.teacher.TeacherDashboard;
import com.ams.util.Session;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        super("Assignment Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 420);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel heading = new JLabel("Assignment Management System", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(UIStyle.PRIMARY_DARK);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));
        root.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(formLabel("Username"));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        usernameField.setFont(UIStyle.FONT_BASE);
        form.add(usernameField);
        form.add(Box.createVerticalStrut(14));

        form.add(formLabel("Password"));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        passwordField.setFont(UIStyle.FONT_BASE);
        form.add(passwordField);
        form.add(Box.createVerticalStrut(20));

        JPanel loginButtonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        loginButtonRow.setOpaque(false);
        JButton loginBtn = UIStyle.primaryButton("Login");
        loginBtn.setPreferredSize(new Dimension(120, 36));
        loginBtn.addActionListener(e -> onLogin());
        loginButtonRow.add(loginBtn);
        form.add(loginButtonRow);

        // Enter key in password field triggers login too
        passwordField.addActionListener(e -> onLogin());

        form.add(Box.createVerticalStrut(10));
        statusLabel.setForeground(UIStyle.DANGER);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        form.add(statusLabel);

        root.add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("<html><center>Contact your administrator if you don't have login details.</center></html>", SwingConstants.CENTER);
        hint.setForeground(UIStyle.TEXT_MUTED);
        hint.setFont(UIStyle.FONT_BASE);
        root.add(hint, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel formLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return l;
    }

    private void onLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both username and password.");
            return;
        }

        AuthService.Result result = authService.login(username, password);
        switch (result) {
            case SUCCESS -> {
                dispose();
                openDashboard();
            }
            case BAD_CREDENTIALS -> statusLabel.setText("Incorrect username or password.");
            case ACCOUNT_DISABLED -> statusLabel.setText("This account has been disabled.");
            case ERROR -> statusLabel.setText("Could not reach the database. Check your connection.");
        }
    }

    private void openDashboard() {
        String role = Session.getCurrentUser().getRole();
        JFrame dashboard = switch (role) {
            case "admin" -> new AdminDashboard();
            case "teacher" -> new TeacherDashboard();
            case "student" -> new StudentDashboard();
            default -> null;
        };
        if (dashboard != null) {
            dashboard.setVisible(true);
        }
    }
}
