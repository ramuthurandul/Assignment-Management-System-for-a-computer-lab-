package com.ams.ui.admin;

import com.ams.dao.SubjectDAO;
import com.ams.dao.SystemLogDAO;
import com.ams.model.Subject;
import com.ams.ui.common.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** "Manage Subjects" use case, including "Add subject", "Edit subject", "Delete subject". */
public class ManageSubjectsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Code", "Name", "Grade", "Description"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Subject> currentList;

    public ManageSubjectsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Manage Subjects"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton add = UIStyle.primaryButton("Add Subject");
        add.addActionListener(e -> openForm(null));
        JButton edit = UIStyle.secondaryButton("Edit Selected");
        edit.addActionListener(e -> editSelected());
        JButton delete = UIStyle.dangerButton("Delete Subject");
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
            currentList = new SubjectDAO().findAll();
            model.setRowCount(0);
            for (Subject s : currentList) {
                model.addRow(new Object[]{ s.getSubjectId(), s.getSubjectCode(), s.getSubjectName(), s.getClassName(), s.getDescription() });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load subjects: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Subject getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a subject first.");
            return null;
        }
        return currentList.get(row);
    }

    private void openForm(Subject existing) {
        Window w = SwingUtilities.getWindowAncestor(this);
        SubjectFormDialog dialog = new SubjectFormDialog((Frame) w, existing);
        dialog.setVisible(true);
        if (dialog.isSaved()) loadData();
    }

    private void editSelected() {
        Subject s = getSelected();
        if (s != null) openForm(s);
    }

    private void deleteSelected() {
        Subject s = getSelected();
        if (s == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete subject \"" + s.getSubjectName() + "\"? This also removes its assignments and enrollments.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            new SubjectDAO().delete(s.getSubjectId());
            new SystemLogDAO().log(null, "Deleted subject: " + s.getSubjectCode());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not delete subject: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
