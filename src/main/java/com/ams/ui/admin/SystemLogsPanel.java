package com.ams.ui.admin;

import com.ams.dao.SystemLogDAO;
import com.ams.model.SystemLog;
import com.ams.ui.common.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** "view systemlogs" use case. */
public class SystemLogsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Timestamp", "Performed By", "Action"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public SystemLogsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UIStyle.title("System Logs"), BorderLayout.WEST);
        JButton refresh = UIStyle.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadData());
        header.add(refresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTable table = new JTable(model);
        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        try {
            model.setRowCount(0);
            for (SystemLog log : new SystemLogDAO().findRecent(200)) {
                model.addRow(new Object[]{
                    log.getTimestamp(),
                    log.getPerformedBy() == null ? "System" : log.getPerformedBy(),
                    log.getAction()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load logs: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
