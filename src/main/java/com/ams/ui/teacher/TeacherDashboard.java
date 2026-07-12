package com.ams.ui.teacher;

import com.ams.ui.common.BaseDashboardFrame;
import com.ams.ui.common.ProfilePanel;

public class TeacherDashboard extends BaseDashboardFrame {

    public TeacherDashboard() {
        super("Assignment Management System - Teacher");

        addSection("performance", "Class Performance", new ClassPerformancePanel());
        addSection("create", "Create Assignment", new CreateAssignmentPanel());
        addSection("grade", "Grade Assignments", new GradeAssignmentPanel());
        addSection("submissions", "Student Submissions", new StudentSubmissionsPanel());
        addSidebarSpacer();
        addSection("profile", "Update Profile", new ProfilePanel());

        showSection("performance");
    }
}
