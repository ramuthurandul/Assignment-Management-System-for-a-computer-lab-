package com.ams.ui.student;

import com.ams.dao.AssignmentDAO;
import com.ams.dao.SubjectDAO;
import com.ams.dao.SubmissionDAO;
import com.ams.model.Assignment;
import com.ams.ui.common.UIStyle;
import com.ams.util.Session;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** "View Dashboard" use case: quick summary for the logged-in student. */
public class StudentHomePanel extends JPanel {

    public StudentHomePanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(UIStyle.title("My Dashboard"), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        int studentId = Session.getStudentId();
        try {
            List<Assignment> assignments = new AssignmentDAO().findByStudent(studentId);
            List<?> subjects = new SubjectDAO().findByStudent(studentId);
            List<?> submissions = new SubmissionDAO().findByStudent(studentId);

            long overdue = assignments.stream()
                .filter(a -> a.getDueDate() != null && a.getDueDate().toLocalDate().isBefore(LocalDate.now()))
                .count();

            cards.add(statCard("Enrolled Subjects", String.valueOf(subjects.size())));
            cards.add(statCard("Assignments Available", String.valueOf(assignments.size())));
            cards.add(statCard("My Submissions", String.valueOf(submissions.size())));
            cards.add(statCard("Overdue Assignments", String.valueOf(overdue)));
        } catch (SQLException e) {
            cards.add(new JLabel("Could not load dashboard: " + e.getMessage()));
        }

        add(cards, BorderLayout.CENTER);
    }

    private JPanel statCard(String label, String value) {
        JPanel card = UIStyle.card();
        card.setLayout(new BorderLayout());
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(UIStyle.PRIMARY);
        JLabel textLabel = new JLabel(label, SwingConstants.CENTER);
        textLabel.setForeground(UIStyle.TEXT_MUTED);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(textLabel, BorderLayout.SOUTH);
        return card;
    }
}
