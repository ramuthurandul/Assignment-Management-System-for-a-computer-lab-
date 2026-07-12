package com.ams.ui.student;

import com.ams.dao.EnrollmentDAO;
import com.ams.dao.StudentDAO;
import com.ams.dao.SubjectDAO;
import com.ams.model.Student;
import com.ams.model.Subject;
import com.ams.ui.common.UIStyle;
import com.ams.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lets a student see every subject offered at the school, but only
 * enroll in the ones that match their own grade. Grade 8 students can
 * see "Grade 9 English" in the list, but the Enroll button will refuse
 * it - matching the requirement that they can view other grades'
 * classes without being able to join them.
 */
public class BrowseSubjectsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Code", "Subject", "Grade", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel myGradeLabel = new JLabel();
    private List<Subject> allSubjects;
    private Set<Integer> enrolledSubjectIds = new HashSet<>();
    private Student myStudent;

    public BrowseSubjectsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(UIStyle.title("Browse Subjects"));
        myGradeLabel.setForeground(UIStyle.TEXT_MUTED);
        titleBox.add(myGradeLabel);
        header.add(titleBox, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton enroll = UIStyle.primaryButton("Enroll");
        enroll.addActionListener(e -> enrollSelected());
        JButton unenroll = UIStyle.dangerButton("Unenroll");
        unenroll.addActionListener(e -> unenrollSelected());
        actions.add(refresh);
        actions.add(enroll);
        actions.add(unenroll);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel note = new JLabel("You can only enroll in subjects that match your own grade. " +
            "Subjects from other grades are shown for reference but can't be joined.");
        note.setForeground(UIStyle.TEXT_MUTED);
        add(note, BorderLayout.SOUTH);

        loadData();
    }

    private void loadData() {
        try {
            myStudent = new StudentDAO().findById(Session.getStudentId());
            myGradeLabel.setText("Your grade: " +
                (myStudent.getClassName() == null ? "Not assigned yet - ask an admin" : myStudent.getClassName()));

            allSubjects = new SubjectDAO().findAll();
            enrolledSubjectIds.clear();
            for (Subject s : new SubjectDAO().findByStudent(Session.getStudentId())) {
                enrolledSubjectIds.add(s.getSubjectId());
            }

            model.setRowCount(0);
            for (Subject s : allSubjects) {
                String status;
                if (enrolledSubjectIds.contains(s.getSubjectId())) {
                    status = "Enrolled";
                } else if (myStudent.getClassId() != null && s.getClassId() == myStudent.getClassId()) {
                    status = "Available";
                } else {
                    status = "Not your grade";
                }
                model.addRow(new Object[]{ s.getSubjectCode(), s.getSubjectName(), s.getClassName(), status });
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
        return allSubjects.get(row);
    }

    private void enrollSelected() {
        Subject s = getSelected();
        if (s == null) return;

        if (myStudent.getClassId() == null) {
            JOptionPane.showMessageDialog(this,
                "You haven't been assigned a grade yet - ask an administrator.",
                "Cannot Enroll", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (s.getClassId() != myStudent.getClassId()) {
            JOptionPane.showMessageDialog(this,
                "\"" + s.getSubjectName() + "\" is a " + s.getClassName() +
                " subject. You're in " + myStudent.getClassName() + ", so you can't join it.",
                "Cannot Enroll", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (enrolledSubjectIds.contains(s.getSubjectId())) {
            JOptionPane.showMessageDialog(this, "You're already enrolled in this subject.");
            return;
        }
        try {
            new EnrollmentDAO().enroll(myStudent.getStudentId(), s.getSubjectId());
            JOptionPane.showMessageDialog(this, "Enrolled in " + s.getSubjectName() + ".");
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not enroll: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void unenrollSelected() {
        Subject s = getSelected();
        if (s == null) return;
        if (!enrolledSubjectIds.contains(s.getSubjectId())) {
            JOptionPane.showMessageDialog(this, "You're not enrolled in this subject.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Unenroll from \"" + s.getSubjectName() + "\"?", "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            new EnrollmentDAO().unenroll(myStudent.getStudentId(), s.getSubjectId());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not unenroll: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
