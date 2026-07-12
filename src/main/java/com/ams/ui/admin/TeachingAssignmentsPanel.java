package com.ams.ui.admin;

import com.ams.dao.SubjectDAO;
import com.ams.dao.SystemLogDAO;
import com.ams.dao.TeacherDAO;
import com.ams.dao.TeachingDAO;
import com.ams.model.Subject;
import com.ams.model.Teacher;
import com.ams.ui.common.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin screen for assigning subjects to teachers (the "teaches" M:N
 * relationship). A teacher can only create/grade assignments for
 * subjects they've been assigned here.
 */
public class TeachingAssignmentsPanel extends JPanel {

    private final JComboBox<Teacher> teacherCombo = new JComboBox<>();
    private final JComboBox<Subject> subjectCombo = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Teacher", "Subject"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<TeachingDAO.Row> currentList;

    public TeachingAssignmentsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(UIStyle.title("Assign Subjects to Teachers"), BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Teacher:"));
        top.add(teacherCombo);
        top.add(new JLabel("Subject:"));
        top.add(subjectCombo);
        JButton assign = UIStyle.primaryButton("Assign");
        assign.addActionListener(e -> assignSelected());
        JButton unassign = UIStyle.dangerButton("Remove Selected Row");
        unassign.addActionListener(e -> unassignSelected());
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        top.add(assign);
        top.add(unassign);
        top.add(refresh);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(top, BorderLayout.NORTH);
        UIStyle.styleTable(table);
        centerWrap.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        loadDropdowns();
        loadData();
    }

    private void loadDropdowns() {
        try {
            teacherCombo.removeAllItems();
            for (Teacher t : new TeacherDAO().findAll()) teacherCombo.addItem(t);
            subjectCombo.removeAllItems();
            for (Subject s : new SubjectDAO().findAll()) subjectCombo.addItem(s);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load teachers/subjects: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        try {
            currentList = new TeachingDAO().findAll();
            model.setRowCount(0);
            for (TeachingDAO.Row row : currentList) {
                model.addRow(new Object[]{ row.teacherName, row.subjectLabel });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load assignments: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void assignSelected() {
        Teacher t = (Teacher) teacherCombo.getSelectedItem();
        Subject s = (Subject) subjectCombo.getSelectedItem();
        if (t == null || s == null) {
            JOptionPane.showMessageDialog(this, "Please select both a teacher and a subject.");
            return;
        }
        try {
            new TeachingDAO().assign(t.getTeacherId(), s.getSubjectId());
            new SystemLogDAO().log(null, "Assigned " + t.getFullName() + " to teach " + s.getSubjectCode());
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not assign: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void unassignSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row to remove.");
            return;
        }
        TeachingDAO.Row r = currentList.get(row);
        try {
            new TeachingDAO().unassign(r.teacherId, r.subjectId);
            new SystemLogDAO().log(null, "Removed teaching assignment: " + r.teacherName + " / " + r.subjectLabel);
            loadData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not remove assignment: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
