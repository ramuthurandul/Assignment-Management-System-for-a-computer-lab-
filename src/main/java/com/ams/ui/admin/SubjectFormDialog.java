package com.ams.ui.admin;

import com.ams.dao.ClassDAO;
import com.ams.dao.SubjectDAO;
import com.ams.dao.SystemLogDAO;
import com.ams.model.ClassRoom;
import com.ams.model.Subject;
import com.ams.ui.common.UIStyle;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * "Add subject" / "Edit subject" use cases. Every subject belongs to a
 * grade/class - this is what lets us later restrict students to only
 * enrolling in subjects that match their own grade.
 */
public class SubjectFormDialog extends JDialog {

    private boolean saved = false;

    public SubjectFormDialog(Frame owner, Subject existing) {
        super(owner, existing == null ? "Add Subject" : "Edit Subject", true);
        setSize(400, 380);
        setLocationRelativeTo(owner);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JComboBox<ClassRoom> classCombo = new JComboBox<>();
        JTextField nameField = new JTextField(existing == null ? "" : existing.getSubjectName());
        JTextField codeField = new JTextField(existing == null ? "" : existing.getSubjectCode());
        JTextArea descArea = new JTextArea(existing == null ? "" : existing.getDescription(), 4, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        panel.add(label("Grade / Class"));
        panel.add(classCombo);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Subject Name"));
        panel.add(nameField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Subject Code"));
        panel.add(codeField);
        panel.add(Box.createVerticalStrut(8));
        panel.add(label("Description"));
        panel.add(new JScrollPane(descArea));
        panel.add(Box.createVerticalStrut(16));

        JLabel status = new JLabel(" ");
        status.setForeground(UIStyle.DANGER);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        try {
            List<ClassRoom> classes = new ClassDAO().findAll();
            for (ClassRoom c : classes) {
                classCombo.addItem(c);
                if (existing != null && c.getClassId() == existing.getClassId()) {
                    classCombo.setSelectedItem(c);
                }
            }
            if (classes.isEmpty()) {
                status.setText("No classes exist yet - create one under Manage Classes first.");
            }
        } catch (SQLException ex) {
            status.setText("Could not load classes: " + ex.getMessage());
        }

        JButton save = UIStyle.primaryButton(existing == null ? "Create Subject" : "Save Changes");
        save.setAlignmentX(Component.LEFT_ALIGNMENT);
        save.addActionListener(e -> {
            String name = nameField.getText().trim();
            String code = codeField.getText().trim();
            String desc = descArea.getText().trim();
            ClassRoom cls = (ClassRoom) classCombo.getSelectedItem();

            if (name.isEmpty() || code.isEmpty()) {
                status.setText("Subject name and code are required.");
                return;
            }
            if (cls == null) {
                status.setText("Please select a grade/class for this subject.");
                return;
            }
            try {
                SubjectDAO dao = new SubjectDAO();
                if (existing == null) {
                    Subject s = new Subject(0, cls.getClassId(), name, code, desc);
                    dao.insert(s);
                    new SystemLogDAO().log(null, "Created subject: " + code);
                } else {
                    existing.setClassId(cls.getClassId());
                    existing.setSubjectName(name);
                    existing.setSubjectCode(code);
                    existing.setDescription(desc);
                    dao.update(existing);
                    new SystemLogDAO().log(null, "Edited subject: " + code);
                }
                saved = true;
                dispose();
            } catch (SQLException ex) {
                status.setText("Database error: " + ex.getMessage());
            }
        });

        panel.add(status);
        panel.add(Box.createVerticalStrut(6));
        panel.add(save);

        setContentPane(panel);
    }

    public boolean isSaved() { return saved; }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIStyle.FONT_BOLD);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
