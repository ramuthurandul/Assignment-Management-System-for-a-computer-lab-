package com.ams.ui.common;

import com.ams.dao.UserDAO;
import com.ams.model.User;
import com.ams.util.Session;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** "Update Profile" + "Change Password" screen shared by student/teacher/admin. */
public class ProfilePanel extends JPanel {

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JLabel usernameLabel = new JLabel();
    private final JLabel roleLabel = new JLabel();
    private final JLabel status = new JLabel(" ");

    public ProfilePanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("My Profile"), BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel card = UIStyle.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; card.add(bold("Username:"), gbc);
        gbc.gridx = 1; card.add(usernameLabel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; card.add(bold("Role:"), gbc);
        gbc.gridx = 1; card.add(roleLabel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; card.add(bold("Full Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; nameField.setColumns(20); card.add(nameField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; card.add(bold("Email:"), gbc);
        gbc.gridx = 1; emailField.setColumns(20); card.add(emailField, gbc);
        row++;

        JButton save = UIStyle.primaryButton("Save Changes");
        save.addActionListener(e -> saveProfile());
        gbc.gridx = 1; gbc.gridy = row; card.add(save, gbc);
        row++;

        JButton changePw = UIStyle.secondaryButton("Change Password");
        changePw.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            new ChangePasswordDialog((Frame) w).setVisible(true);
        });
        gbc.gridx = 1; gbc.gridy = row; card.add(changePw, gbc);
        row++;

        gbc.gridx = 1; gbc.gridy = row; card.add(status, gbc);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.setOpaque(false);
        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);

        loadUser();
    }

    private void loadUser() {
        User u = Session.getCurrentUser();
        usernameLabel.setText(u.getUsername());
        roleLabel.setText(capitalize(u.getRole()));
        nameField.setText(u.getFullName());
        emailField.setText(u.getEmail());
    }

    private void saveProfile() {
        User u = Session.getCurrentUser();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        if (name.isEmpty() || email.isEmpty()) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Name and email cannot be empty.");
            return;
        }
        try {
            new UserDAO().updateProfile(u.getUserId(), name, email);
            u.setFullName(name);
            u.setEmail(email);
            status.setForeground(UIStyle.SUCCESS);
            status.setText("Profile updated.");
        } catch (SQLException e) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Database error: " + e.getMessage());
        }
    }

    private JLabel bold(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        return l;
    }

    private String capitalize(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
