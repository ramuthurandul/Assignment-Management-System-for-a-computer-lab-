package com.ams.ui.teacher;

import com.ams.dao.SubmissionDAO;
import com.ams.model.Submission;
import com.ams.ui.common.UIStyle;
import com.ams.util.FileStorage;
import com.ams.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.List;

/** "view student Submissions" + "Download Submissions" use cases. */
public class StudentSubmissionsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Student", "Assignment", "Submitted On", "Status", "Has File"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Submission> currentList;

    public StudentSubmissionsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Student Submissions"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton download = UIStyle.primaryButton("Download Selected");
        download.addActionListener(e -> downloadSelected());
        actions.add(refresh);
        actions.add(download);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            currentList = new SubmissionDAO().findByTeacher(Session.getTeacherId());
            model.setRowCount(0);
            for (Submission s : currentList) {
                model.addRow(new Object[]{
                    s.getStudentName(), s.getAssignmentTitle(), s.getSubmissionDate(), s.getStatus(),
                    (s.getSubmissionPath() != null && !s.getSubmissionPath().isBlank()) ? "Yes" : "No"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load submissions: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void downloadSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a submission first.");
            return;
        }
        Submission s = currentList.get(row);
        if (s.getSubmissionPath() == null || !FileStorage.exists(s.getSubmissionPath())) {
            JOptionPane.showMessageDialog(this, "This submission has no file attached.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(FileStorage.resolve(s.getSubmissionPath()).getFileName().toString()));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.copy(FileStorage.resolve(s.getSubmissionPath()), chooser.getSelectedFile().toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this, "Downloaded successfully.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Download failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
