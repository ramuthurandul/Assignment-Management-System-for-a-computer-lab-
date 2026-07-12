package com.ams.ui.common;

import com.ams.dao.UserDAO;
import com.ams.util.PasswordUtil;
import com.ams.util.Session;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Reusable "Change Password" dialog available to every role. */
public class ChangePasswordDialog extends JDialog {

    public ChangePasswordDialog(Frame owner) {
        super(owner, "Change Password", true);
        setSize(360, 260);
        setLocationRelativeTo(owner);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPasswordField currentPw = new JPasswordField();
        JPasswordField newPw = new JPasswordField();
        JPasswordField confirmPw = new JPasswordField();

        panel.add(label("Current Password"));
        panel.add(currentPw);
        panel.add(Box.createVerticalStrut(10));
        panel.add(label("New Password"));
        panel.add(newPw);
        panel.add(Box.createVerticalStrut(10));
        panel.add(label("Confirm New Password"));
        panel.add(confirmPw);
        panel.add(Box.createVerticalStrut(16));

        JLabel status = new JLabel(" ");
        status.setForeground(UIStyle.DANGER);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton save = UIStyle.primaryButton("Update Password");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            String current = new String(currentPw.getPassword());
            String next = new String(newPw.getPassword());
            String confirm = new String(confirmPw.getPassword());

            UserDAO userDAO = new UserDAO();
            var user = Session.getCurrentUser();
            if (!PasswordUtil.matches(current, user.getPasswordHash())) {
                status.setText("Current password is incorrect.");
                return;
            }
            if (next.length() < 4) {
                status.setText("New password must be at least 4 characters.");
                return;
            }
            if (!next.equals(confirm)) {
                status.setText("New passwords do not match.");
                return;
            }
            try {
                String hash = PasswordUtil.hash(next);
                userDAO.updatePassword(user.getUserId(), hash);
                user.setPasswordHash(hash);
                JOptionPane.showMessageDialog(this, "Password updated successfully.");
                dispose();
            } catch (SQLException ex) {
                status.setText("Database error: " + ex.getMessage());
            }
        });

        panel.add(status);
        panel.add(Box.createVerticalStrut(6));
        panel.add(save);

        setContentPane(panel);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
