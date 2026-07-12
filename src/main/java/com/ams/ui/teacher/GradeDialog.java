package com.ams.ui.teacher;

import com.ams.dao.SubmissionDAO;
import com.ams.model.Submission;
import com.ams.ui.common.UIStyle;
import com.ams.util.FileStorage;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

public class GradeDialog extends JDialog {

    public GradeDialog(Frame owner, Submission submission) {
        super(owner, "Grade Submission - " + submission.getStudentName(), true);
        setSize(440, 380);
        setLocationRelativeTo(owner);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(info("Assignment: " + submission.getAssignmentTitle()));
        panel.add(info("Student: " + submission.getStudentName()));
        panel.add(info("Max Marks: " + submission.getMaxMarks()));
        panel.add(Box.createVerticalStrut(12));

        JTextField marksField = new JTextField(submission.getMarks() == null ? "" : submission.getMarks().toString());
        panel.add(label("Marks"));
        panel.add(marksField);
        panel.add(Box.createVerticalStrut(10));

        JTextArea feedbackArea = new JTextArea(submission.getFeedback() == null ? "" : submission.getFeedback(), 4, 20);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        panel.add(label("Feedback"));
        panel.add(new JScrollPane(feedbackArea));
        panel.add(Box.createVerticalStrut(10));

        JTextField fileField = new JTextField();
        fileField.setEditable(false);
        JButton browse = UIStyle.secondaryButton("Choose Checked File...");
        final File[] chosen = new File[1];
        browse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                chosen[0] = chooser.getSelectedFile();
                fileField.setText(chosen[0].getName());
            }
        });
        JPanel filePanel = new JPanel(new BorderLayout(8, 0));
        filePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filePanel.add(fileField, BorderLayout.CENTER);
        filePanel.add(browse, BorderLayout.EAST);
        panel.add(label("Upload Checked Assignment (optional)"));
        panel.add(filePanel);
        panel.add(Box.createVerticalStrut(16));

        JLabel status = new JLabel(" ");
        status.setForeground(UIStyle.DANGER);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton save = UIStyle.primaryButton("Save Grade");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            BigDecimal marks;
            try {
                marks = new BigDecimal(marksField.getText().trim());
            } catch (NumberFormatException ex) {
                status.setText("Marks must be a number.");
                return;
            }
            try {
                String checkedPath = submission.getCheckedFilePath();
                if (chosen[0] != null) {
                    checkedPath = FileStorage.store(chosen[0].toPath(), "checked");
                }
                new SubmissionDAO().grade(submission.getSubmissionId(), marks,
                    feedbackArea.getText().trim(), checkedPath);
                JOptionPane.showMessageDialog(this, "Grade saved.");
                dispose();
            } catch (IOException | SQLException ex) {
                status.setText("Error: " + ex.getMessage());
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

    private JLabel info(String text) {
        JLabel l = new JLabel(text);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
