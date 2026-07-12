package com.ams.ui.student;

import com.ams.dao.SubmissionDAO;
import com.ams.model.Submission;
import com.ams.ui.common.UIStyle;
import com.ams.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** "View submission history" use case. */
public class SubmissionHistoryPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Assignment", "Submitted On", "Status", "Marks"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public SubmissionHistoryPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Submission History"), BorderLayout.WEST);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        header.add(refresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTable table = new JTable(model);
        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            for (Submission s : new SubmissionDAO().findByStudent(Session.getStudentId())) {
                model.addRow(new Object[]{
                    s.getAssignmentTitle(), s.getSubmissionDate(), s.getStatus(),
                    s.getMarks() == null ? "-" : s.getMarks()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load history: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
