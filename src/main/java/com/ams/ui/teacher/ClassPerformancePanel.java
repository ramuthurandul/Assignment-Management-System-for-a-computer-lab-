package com.ams.ui.teacher;

import com.ams.dao.SubjectDAO;
import com.ams.dao.StudentDAO;
import com.ams.dao.SubmissionDAO;
import com.ams.model.Student;
import com.ams.model.Subject;
import com.ams.model.Submission;
import com.ams.ui.common.UIStyle;
import com.ams.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** "view class performance" use case: average marks per student, per subject. */
public class ClassPerformancePanel extends JPanel {

    private final JComboBox<Subject> subjectCombo = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Student", "Submissions", "Graded", "Average Marks"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public ClassPerformancePanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(UIStyle.title("Class Performance"), BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Subject:"));
        top.add(subjectCombo);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        top.add(refresh);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(top, BorderLayout.NORTH);
        JTable table = new JTable(model);
        UIStyle.styleTable(table);
        centerWrap.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        subjectCombo.addActionListener(e -> loadData());
        loadSubjects();
    }

    private void loadSubjects() {
        try {
            subjectCombo.removeAllItems();
            for (Subject s : new SubjectDAO().findByTeacher(Session.getTeacherId())) {
                subjectCombo.addItem(s);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load subjects: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        Subject subject = (Subject) subjectCombo.getSelectedItem();
        model.setRowCount(0);
        if (subject == null) return;
        try {
            List<Student> students = new StudentDAO().findBySubject(subject.getSubjectId());
            List<Submission> allSubmissions = new SubmissionDAO().findByTeacher(Session.getTeacherId());

            for (Student st : students) {
                int total = 0, graded = 0;
                BigDecimal sum = BigDecimal.ZERO;
                for (Submission sub : allSubmissions) {
                    if (sub.getStudentId() == st.getStudentId()) {
                        total++;
                        if (sub.getMarks() != null) {
                            graded++;
                            sum = sum.add(sub.getMarks());
                        }
                    }
                }
                String avg = graded == 0 ? "-" :
                    sum.divide(BigDecimal.valueOf(graded), 2, RoundingMode.HALF_UP).toString();
                model.addRow(new Object[]{ st.getFullName(), total, graded, avg });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load performance data: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
