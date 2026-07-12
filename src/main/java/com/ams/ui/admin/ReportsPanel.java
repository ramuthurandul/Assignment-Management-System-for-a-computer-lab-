package com.ams.ui.admin;

import com.ams.dao.ReportDAO;
import com.ams.dao.SystemLogDAO;
import com.ams.model.Report;
import com.ams.ui.common.UIStyle;
import com.ams.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** "Generate reports" use case: builds a simple text summary report and saves it to disk. */
public class ReportsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID", "Type", "Generated On", "File"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("Generate Reports"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        JButton generate = UIStyle.primaryButton("Generate System Summary Report");
        generate.addActionListener(e -> generateReport());
        actions.add(refresh);
        actions.add(generate);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTable table = new JTable(model);
        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            for (Report r : new ReportDAO().findAll()) {
                model.addRow(new Object[]{ r.getReportId(), r.getType(), r.getGeneratedOn(), r.getFilePath() });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load reports: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateReport() {
        try {
            ReportDAO dao = new ReportDAO();
            int students = dao.countStudents();
            int teachers = dao.countTeachers();
            int subjects = dao.countSubjects();
            int assignments = dao.countAssignments();
            int submissions = dao.countSubmissions();
            int ungraded = dao.countUngradedSubmissions();

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path dir = Paths.get("reports");
            Files.createDirectories(dir);
            Path file = dir.resolve("system_summary_" + timestamp + ".txt");

            String content = """
                Assignment Management System - System Summary Report
                Generated: %s

                Total Students:    %d
                Total Teachers:    %d
                Total Subjects:    %d
                Total Assignments: %d
                Total Submissions: %d
                Ungraded Submissions: %d
                """.formatted(LocalDateTime.now(), students, teachers, subjects, assignments, submissions, ungraded);

            Files.writeString(file, content);

            Integer adminId = Session.getAdminId();
            if (adminId != null) {
                dao.insert("System Summary", adminId, file.toString());
            }
            new SystemLogDAO().log(null, "Generated system summary report");

            JOptionPane.showMessageDialog(this, "Report generated:\n" + file.toAbsolutePath());
            loadData();
        } catch (IOException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not generate report: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
