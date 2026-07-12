package com.ams.ui.student;

import com.ams.dao.AssignmentDAO;
import com.ams.model.Assignment;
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

/**
 * "View Assignment" + include "Download Assignment" use case.
 * Also opens the upload dialog for "Upload Assignment" (extends "View submission history").
 */
public class ViewAssignmentsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Title", "Subject", "Teacher", "Due Date", "Has File"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Assignment> currentList;

    public ViewAssignmentsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Assignments"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton download = UIStyle.secondaryButton("Download File");
        download.addActionListener(e -> downloadSelected());
        JButton upload = UIStyle.primaryButton("Upload Submission");
        upload.addActionListener(e -> uploadSelected());
        actions.add(refresh);
        actions.add(download);
        actions.add(upload);
        header.add(actions, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            currentList = new AssignmentDAO().findByStudent(Session.getStudentId());
            model.setRowCount(0);
            for (Assignment a : currentList) {
                model.addRow(new Object[]{
                    a.getAssignmentId(), a.getTitle(), a.getSubjectName(), a.getTeacherName(),
                    a.getDueDate(), (a.getFilePath() != null && !a.getFilePath().isBlank()) ? "Yes" : "No"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load assignments: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Assignment getSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an assignment first.");
            return null;
        }
        return currentList.get(row);
    }

    private void downloadSelected() {
        Assignment a = getSelected();
        if (a == null) return;
        if (a.getFilePath() == null || a.getFilePath().isBlank() || !FileStorage.exists(a.getFilePath())) {
            JOptionPane.showMessageDialog(this, "This assignment has no attached file.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(FileStorage.resolve(a.getFilePath()).getFileName().toString()));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Files.copy(FileStorage.resolve(a.getFilePath()), chooser.getSelectedFile().toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                JOptionPane.showMessageDialog(this, "Downloaded successfully.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Download failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void uploadSelected() {
        Assignment a = getSelected();
        if (a == null) return;
        Window w = SwingUtilities.getWindowAncestor(this);
        UploadDialog dialog = new UploadDialog((Frame) w, a);
        dialog.setVisible(true);
    }
}
