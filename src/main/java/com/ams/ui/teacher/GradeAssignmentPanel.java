package com.ams.ui.teacher;

import com.ams.dao.AssignmentDAO;
import com.ams.dao.SubmissionDAO;
import com.ams.model.Assignment;
import com.ams.model.Submission;
import com.ams.ui.common.UIStyle;
import com.ams.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * "Grade Assignment" use case, including "upload Checked Assignment"
 * and "Add feedback" - both handled inside GradeDialog.
 */
public class GradeAssignmentPanel extends JPanel {

    private final JComboBox<Assignment> assignmentCombo = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Student", "Submitted On", "Status", "Marks", "Feedback"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Submission> currentList;

    public GradeAssignmentPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Grade Assignments"), BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Assignment:"));
        top.add(assignmentCombo);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadSubmissions());
        top.add(refresh);
        JButton grade = UIStyle.primaryButton("Grade Selected");
        grade.addActionListener(e -> gradeSelected());
        top.add(grade);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(top, BorderLayout.NORTH);
        UIStyle.styleTable(table);
        centerWrap.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        assignmentCombo.addActionListener(e -> loadSubmissions());
        loadAssignments();
    }

    private void loadAssignments() {
        try {
            assignmentCombo.removeAllItems();
            for (Assignment a : new AssignmentDAO().findByTeacher(Session.getTeacherId())) {
                assignmentCombo.addItem(a);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load assignments: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSubmissions() {
        Assignment a = (Assignment) assignmentCombo.getSelectedItem();
        model.setRowCount(0);
        if (a == null) return;
        try {
            currentList = new SubmissionDAO().findByAssignment(a.getAssignmentId());
            for (Submission s : currentList) {
                model.addRow(new Object[]{
                    s.getStudentName(), s.getSubmissionDate(), s.getStatus(),
                    s.getMarks() == null ? "-" : s.getMarks(),
                    s.getFeedback() == null ? "" : s.getFeedback()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load submissions: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void gradeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a submission first.");
            return;
        }
        Submission s = currentList.get(row);
        Window w = SwingUtilities.getWindowAncestor(this);
        GradeDialog dialog = new GradeDialog((Frame) w, s);
        dialog.setVisible(true);
        loadSubmissions(); // refresh after grading
    }
}
