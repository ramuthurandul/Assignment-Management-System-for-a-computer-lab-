package com.ams.ui.admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.ams.dao.ClassDAO;
import com.ams.dao.SystemLogDAO;
import com.ams.model.ClassRoom;
import com.ams.ui.common.UIStyle;

/** "Manage classes" use case. */
public class ManageClassesPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Class Name"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<ClassRoom> currentList;

    public ManageClassesPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Manage Classes"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        //JButton refresh = UIStyle.secondaryButton("Refresh");
        JButton refresh = UIStyle.primaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton add = UIStyle.primaryButton("Add Class");
        add.addActionListener(e -> addClass());
        JButton edit = UIStyle.secondaryButton("Rename Selected");
        edit.addActionListener(e -> renameSelected());
        JButton delete = UIStyle.dangerButton("Delete Class");
        delete.addActionListener(e -> deleteSelected());
        actions.add(refresh);
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            currentList = new ClassDAO().findAll();
            model.setRowCount(0);
            for (ClassRoom c : currentList) {
                model.addRow(new Object[]{ c.getClassId(), c.getClassName() });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load classes: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ClassRoom getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a class first.");
            return null;
        }
        return currentList.get(row);
    }

    private void addClass() {
        String name = JOptionPane.showInputDialog(this, "New class name (e.g. Grade 12 - A):");
        if (name == null || name.trim().isEmpty()) return;
        try {
            new ClassDAO().insert(name.trim());
            new SystemLogDAO().log(null, "Created class: " + name.trim());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not create class: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renameSelected() {
        ClassRoom c = getSelected();
        if (c == null) return;
        String name = JOptionPane.showInputDialog(this, "Rename class:", c.getClassName());
        if (name == null || name.trim().isEmpty()) return;
        try {
            new ClassDAO().update(c.getClassId(), name.trim());
            new SystemLogDAO().log(null, "Renamed class to: " + name.trim());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not rename class: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        ClassRoom c = getSelected();
        if (c == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete class \"" + c.getClassName() + "\"? Students/teachers assigned to it will become unassigned.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            new ClassDAO().delete(c.getClassId());
            new SystemLogDAO().log(null, "Deleted class: " + c.getClassName());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not delete class: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
