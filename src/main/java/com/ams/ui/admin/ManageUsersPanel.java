package com.ams.ui.admin;

import com.ams.dao.SystemLogDAO;
import com.ams.dao.UserDAO;
import com.ams.model.User;
import com.ams.ui.common.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * "Manage Users" use case, including "Add user", "Edit user", and
 * "Delete user" (all «include»d children of Manage Users).
 */
public class ManageUsersPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Full Name", "Username", "Email", "Role", "Active"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<User> currentList;

    public ManageUsersPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Manage Users"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton add = UIStyle.primaryButton("Add User");
        add.addActionListener(e -> openForm(null));
        JButton edit = UIStyle.secondaryButton("Edit Selected");
        edit.addActionListener(e -> editSelected());
        JButton toggle = UIStyle.secondaryButton("Enable/Disable");
        toggle.addActionListener(e -> toggleSelected());
        JButton delete = UIStyle.dangerButton("Delete User");
        delete.addActionListener(e -> deleteSelected());
        actions.add(refresh);
        actions.add(add);
        actions.add(edit);
        actions.add(toggle);
        actions.add(delete);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            currentList = new UserDAO().findAll();
            model.setRowCount(0);
            for (User u : currentList) {
                model.addRow(new Object[]{
                    u.getUserId(), u.getFullName(), u.getUsername(), u.getEmail(),
                    u.getRole(), u.isActive() ? "Yes" : "No"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load users: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private User getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user first.");
            return null;
        }
        return currentList.get(row);
    }

    private void openForm(User existing) {
        Window w = SwingUtilities.getWindowAncestor(this);
        UserFormDialog dialog = new UserFormDialog((Frame) w, existing);
        dialog.setVisible(true);
        if (dialog.isSaved()) loadData();
    }

    private void editSelected() {
        User u = getSelected();
        if (u != null) openForm(u);
    }

    private void toggleSelected() {
        User u = getSelected();
        if (u == null) return;
        try {
            new UserDAO().setActive(u.getUserId(), !u.isActive());
            new SystemLogDAO().log(null, (u.isActive() ? "Disabled" : "Enabled") + " user: " + u.getUsername());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        User u = getSelected();
        if (u == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete user \"" + u.getFullName() + "\"? This also removes their student/teacher/admin record " +
            "and cannot be undone.", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            new UserDAO().delete(u.getUserId());
            new SystemLogDAO().log(null, "Deleted user: " + u.getUsername());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not delete user: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
