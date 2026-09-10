package com.ams.ui.admin;

import java.awt.Component;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import com.ams.dao.AdminDAO;
import com.ams.dao.ClassDAO;
import com.ams.dao.StudentDAO;
import com.ams.dao.SystemLogDAO;
import com.ams.dao.TeacherDAO;
import com.ams.dao.UserDAO;
import com.ams.model.ClassRoom;
import com.ams.model.User;
import com.ams.ui.common.UIStyle;
import com.ams.util.PasswordUtil;

/**
 * "Add user" / "Edit user" use cases in one dialog. When adding a
 * student or teacher, also lets the admin pick their class (feeds the
 * `students`/`teachers` subtype tables).
 */
public class UserFormDialog extends JDialog {

    private boolean saved = false;

    public UserFormDialog(Frame owner, User existing) {
        super(owner, existing == null ? "Add User" : "Edit User", true);
        setSize(420, 480);
        setLocationRelativeTo(owner);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField nameField = new JTextField(existing == null ? "" : existing.getFullName());
        JTextField usernameField = new JTextField(existing == null ? "" : existing.getUsername());
        JTextField emailField = new JTextField(existing == null ? "" : existing.getEmail());
        JPasswordField passwordField = new JPasswordField();
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"student", "teacher", "admin"});
        JComboBox<ClassRoom> classCombo = new JComboBox<>();
        classCombo.addItem(null);

        try {
            List<ClassRoom> classes = new ClassDAO().findAll();
            for (ClassRoom c : classes) classCombo.addItem(c);
        } catch (SQLException ignored) { }

        if (existing != null) {
            roleCombo.setSelectedItem(existing.getRole());
            roleCombo.setEnabled(false); // role changes aren't supported after creation
            usernameField.setEnabled(false);
        }

        panel.add(label("Full Name"));
        panel.add(nameField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Username"));
        panel.add(usernameField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Email"));
        panel.add(emailField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label(existing == null ? "Password" : "New Password (leave blank to keep current)"));
        panel.add(passwordField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Role"));
        panel.add(roleCombo);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Class (students & teachers only)"));
        panel.add(classCombo);
        panel.add(Box.createVerticalStrut(16));

        JLabel status = new JLabel(" ");
        status.setForeground(UIStyle.DANGER);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel saveRow = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
        saveRow.setOpaque(false);
        JButton save = UIStyle.primaryButton(existing == null ? "Create User" : "Save Changes");
        save.setPreferredSize(new java.awt.Dimension(140, 36));
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();
            ClassRoom cls = (ClassRoom) classCombo.getSelectedItem();

            if (name.isEmpty() || username.isEmpty() || email.isEmpty()) {
                status.setText("Name, username, and email are required.");
                return;
            }

            try {
                UserDAO userDAO = new UserDAO();
                if (existing == null) {
                    if (password.isEmpty()) {
                        status.setText("Password is required for a new user.");
                        return;
                    }
                    if (userDAO.usernameExists(username)) {
                        status.setText("That username is already taken.");
                        return;
                    }
                    User u = new User();
                    u.setFullName(name);
                    u.setUsername(username);
                    u.setEmail(email);
                    u.setPasswordHash(PasswordUtil.hash(password));
                    u.setRole(role);
                    u.setActive(true);
                    int userId = userDAO.insert(u);

                    switch (role) {
                        case "student" -> new StudentDAO().insert(userId, cls == null ? null : cls.getClassId());
                        case "teacher" -> new TeacherDAO().insert(userId, cls == null ? null : cls.getClassId());
                        case "admin" -> new AdminDAO().insert(userId);
                    }
                    new SystemLogDAO().log(null, "Created new " + role + " account: " + username);
                } else {
                    userDAO.updateProfile(existing.getUserId(), name, email);
                    if (!password.isEmpty()) {
                        userDAO.updatePassword(existing.getUserId(), PasswordUtil.hash(password));
                    }
                    if ("student".equals(existing.getRole()) && cls != null) {
                        var student = new StudentDAO().findByUserId(existing.getUserId());
                        if (student != null) new StudentDAO().updateClass(student.getStudentId(), cls.getClassId());
                    }
                    new SystemLogDAO().log(null, "Edited user account: " + existing.getUsername());
                }
                saved = true;
                dispose();
            } catch (SQLException ex) {
                status.setText("Database error: " + ex.getMessage());
            }
        });

        panel.add(status);
        panel.add(Box.createVerticalStrut(6));
        saveRow.add(save);
        panel.add(saveRow);

        setContentPane(panel);
    }

    public boolean isSaved() { return saved; }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
