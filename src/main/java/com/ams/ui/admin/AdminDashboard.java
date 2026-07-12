package com.ams.ui.admin;

import com.ams.ui.common.BaseDashboardFrame;
import com.ams.ui.common.ProfilePanel;

public class AdminDashboard extends BaseDashboardFrame {

    public AdminDashboard() {
        super("Assignment Management System - Admin");

        addSection("users", "Manage Users", new ManageUsersPanel());
        addSection("subjects", "Manage Subjects", new ManageSubjectsPanel());
        addSection("teaching", "Assign Subjects to Teachers", new TeachingAssignmentsPanel());
        addSection("classes", "Manage Classes", new ManageClassesPanel());
        addSection("settings", "System Settings", new SystemSettingsPanel());
        addSection("reports", "Generate Reports", new ReportsPanel());
        addSection("logs", "View System Logs", new SystemLogsPanel());
        addSection("backup", "Backup Database", new BackupPanel());
        addSidebarSpacer();
        addSection("profile", "Update Profile", new ProfilePanel());

        showSection("users");
    }
}
