package com.ams.ui.student;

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

/** "view results" + include "View marked Paper" use case. */
public class ViewResultsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Assignment", "Marks", "Max Marks", "Feedback", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Submission> currentList;

    public ViewResultsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("My Results"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton viewPaper = UIStyle.primaryButton("View Marked Paper");
        viewPaper.addActionListener(e -> viewMarkedPaper());
        actions.add(refresh);
        actions.add(viewPaper);
        header.add(actions, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            currentList = new SubmissionDAO().findByStudent(Session.getStudentId());
            model.setRowCount(0);
            for (Submission s : currentList) {
                model.addRow(new Object[]{
                    s.getAssignmentTitle(),
                    s.getMarks() == null ? "Not graded" : s.getMarks(),
                    s.getMaxMarks(),
                    s.getFeedback() == null ? "" : s.getFeedback(),
                    s.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load results: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewMarkedPaper() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a result first.");
            return;
        }
        Submission s = currentList.get(row);
        if (s.getCheckedFilePath() == null || !FileStorage.exists(s.getCheckedFilePath())) {
            JOptionPane.showMessageDialog(this, "No marked paper has been uploaded for this submission yet.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(FileStorage.resolve(s.getCheckedFilePath()).getFileName().toString()));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.copy(FileStorage.resolve(s.getCheckedFilePath()), chooser.getSelectedFile().toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this, "Marked paper saved successfully.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
