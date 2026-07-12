package com.ams.ui.student;

import com.ams.ui.common.BaseDashboardFrame;
import com.ams.ui.common.ProfilePanel;

public class StudentDashboard extends BaseDashboardFrame {

    public StudentDashboard() {
        super("Assignment Management System - Student");

        addSection("dashboard", "Dashboard", new StudentHomePanel());
        addSection("subjects", "Browse / Enroll Subjects", new BrowseSubjectsPanel());
        addSection("assignments", "View Assignments", new ViewAssignmentsPanel());
        addSection("results", "View Results", new ViewResultsPanel());
        addSection("history", "Submission History", new SubmissionHistoryPanel());
        addSidebarSpacer();
        addSection("profile", "Update Profile", new ProfilePanel());

        showSection("dashboard");
    }
}
