package com.ams.ui.teacher;

import com.ams.dao.AssignmentDAO;
import com.ams.dao.SubjectDAO;
import com.ams.model.Assignment;
import com.ams.model.Subject;
import com.ams.ui.common.UIStyle;
import com.ams.util.FileStorage;
import com.ams.util.Session;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * "create assignment" use case, including "upload assignment file".
 */
public class CreateAssignmentPanel extends JPanel {

    private final JComboBox<Subject> subjectCombo = new JComboBox<>();
    private final JTextField titleField = new JTextField();
    private final JTextArea descriptionArea = new JTextArea(4, 20);
    private final JTextField dueDateField = new JTextField(); // yyyy-MM-dd
    private final JTextField maxMarksField = new JTextField("100");
    private final JTextField fileField = new JTextField();
    private final JLabel status = new JLabel(" ");
    private File chosenFile;

    public CreateAssignmentPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(UIStyle.title("Create Assignment"), BorderLayout.NORTH);

        JPanel form = UIStyle.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(form, gbc, row++, "Subject", subjectCombo);
        titleField.setColumns(25);
        addRow(form, gbc, row++, "Title", titleField);

        gbc.gridx = 0; gbc.gridy = row; gbc.fill = GridBagConstraints.NONE;
        form.add(bold("Description"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH;
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        form.add(new JScrollPane(descriptionArea), gbc);
        row++;

        dueDateField.setColumns(12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addRow(form, gbc, row++, "Due Date (yyyy-mm-dd)", dueDateField);

        maxMarksField.setColumns(6);
        addRow(form, gbc, row++, "Max Marks", maxMarksField);

        JButton browse = UIStyle.secondaryButton("Choose File...");
        browse.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                chosenFile = chooser.getSelectedFile();
                fileField.setText(chosenFile.getName());
            }
        });
        fileField.setEditable(false);
        JPanel filePanel = new JPanel(new BorderLayout(8, 0));
        filePanel.setOpaque(false);
        filePanel.add(fileField, BorderLayout.CENTER);
        filePanel.add(browse, BorderLayout.EAST);
        addRow(form, gbc, row++, "Attachment (optional)", filePanel);

        JButton create = UIStyle.primaryButton("Create Assignment");
        create.addActionListener(e -> createAssignment());
        gbc.gridx = 1; gbc.gridy = row++; form.add(create, gbc);

        gbc.gridx = 1; gbc.gridy = row; form.add(status, gbc);

        loadSubjects();

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.setOpaque(false);
        wrapper.add(form);
        add(wrapper, BorderLayout.CENTER);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        form.add(bold(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(field, gbc);
    }

    private JLabel bold(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        return l;
    }

    private void loadSubjects() {
        try {
            List<Subject> subjects = new SubjectDAO().findByTeacher(Session.getTeacherId());
            subjectCombo.removeAllItems();
            for (Subject s : subjects) subjectCombo.addItem(s);
        } catch (SQLException e) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Could not load subjects: " + e.getMessage());
        }
    }

    private void createAssignment() {
        Subject subject = (Subject) subjectCombo.getSelectedItem();
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dueDateText = dueDateField.getText().trim();

        if (subject == null) {
            status.setForeground(UIStyle.DANGER);
            status.setText("You are not assigned to teach any subject yet - ask an admin.");
            return;
        }
        if (title.isEmpty()) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Title is required.");
            return;
        }

        Date dueDate = null;
        if (!dueDateText.isEmpty()) {
            try {
                dueDate = Date.valueOf(LocalDate.parse(dueDateText));
            } catch (Exception ex) {
                status.setForeground(UIStyle.DANGER);
                status.setText("Due date must be in yyyy-mm-dd format.");
                return;
            }
        }

        BigDecimal maxMarks;
        try {
            maxMarks = new BigDecimal(maxMarksField.getText().trim());
        } catch (NumberFormatException ex) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Max marks must be a number.");
            return;
        }

        try {
            String filePath = null;
            if (chosenFile != null) {
                filePath = FileStorage.store(chosenFile.toPath(), "assignments");
            }

            Assignment a = new Assignment();
            a.setSubjectId(subject.getSubjectId());
            a.setTeacherId(Session.getTeacherId());
            a.setTitle(title);
            a.setDescription(description);
            a.setDueDate(dueDate);
            a.setFilePath(filePath);
            a.setMaxMarks(maxMarks);
            new AssignmentDAO().insert(a);

            status.setForeground(UIStyle.SUCCESS);
            status.setText("Assignment created successfully.");
            titleField.setText("");
            descriptionArea.setText("");
            dueDateField.setText("");
            fileField.setText("");
            chosenFile = null;
        } catch (IOException | SQLException ex) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Error: " + ex.getMessage());
        }
    }
}
