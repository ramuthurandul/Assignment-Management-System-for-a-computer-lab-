package com.ams.ui.student;

import com.ams.dao.SubmissionDAO;
import com.ams.model.Assignment;
import com.ams.ui.common.UIStyle;
import com.ams.util.FileStorage;
import com.ams.util.Session;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * "Upload assignment" use case, with the included "Add description to
 * Assignment" step folded into the same form.
 */
public class UploadDialog extends JDialog {

    public UploadDialog(Frame owner, Assignment assignment) {
        super(owner, "Upload Submission - " + assignment.getTitle(), true);
        setSize(420, 300);
        setLocationRelativeTo(owner);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel dueInfo = new JLabel("Due date: " + (assignment.getDueDate() == null ? "N/A" : assignment.getDueDate()));
        dueInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(dueInfo);
        panel.add(Box.createVerticalStrut(12));

        JTextField fileField = new JTextField();
        fileField.setEditable(false);
        JButton browse = UIStyle.secondaryButton("Choose File...");
        final File[] chosenFile = new File[1];
        browse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                chosenFile[0] = chooser.getSelectedFile();
                fileField.setText(chosenFile[0].getName());
            }
        });

        JPanel filePanel = new JPanel(new BorderLayout(8, 0));
        filePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filePanel.add(fileField, BorderLayout.CENTER);
        filePanel.add(browse, BorderLayout.EAST);
        panel.add(label("Submission File"));
        panel.add(filePanel);
        panel.add(Box.createVerticalStrut(12));

        JTextArea descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        panel.add(label("Description (optional)"));
        panel.add(new JScrollPane(descriptionArea));
        panel.add(Box.createVerticalStrut(16));

        JLabel status = new JLabel(" ");
        status.setForeground(UIStyle.DANGER);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton submit = UIStyle.primaryButton("Submit");
        submit.setAlignmentX(Component.LEFT_ALIGNMENT);
        submit.addActionListener(e -> {
            if (chosenFile[0] == null) {
                status.setText("Please choose a file to upload.");
                return;
            }
            try {
                String relPath = FileStorage.store(chosenFile[0].toPath(), "submissions");
                boolean isLate = assignment.getDueDate() != null &&
                    LocalDate.now().isAfter(assignment.getDueDate().toLocalDate());
                new SubmissionDAO().upload(assignment.getAssignmentId(), Session.getStudentId(),
                    relPath, descriptionArea.getText().trim(), isLate);
                JOptionPane.showMessageDialog(this, "Submission uploaded successfully" +
                    (isLate ? " (marked late)." : "."));
                dispose();
            } catch (IOException | SQLException ex) {
                status.setText("Upload failed: " + ex.getMessage());
            }
        });

        panel.add(status);
        panel.add(Box.createVerticalStrut(6));
        panel.add(submit);

        setContentPane(panel);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
