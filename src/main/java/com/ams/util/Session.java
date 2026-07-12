package com.ams.util;

import com.ams.model.User;

/**
 * Holds the currently logged-in user for the lifetime of the running
 * application. A Swing desktop app is single-user per process, so a
 * simple static holder is sufficient (no need for a session token).
 */
public final class Session {

    private static User currentUser;
    private static Integer studentId;
    private static Integer teacherId;
    private static Integer adminId;

    private Session() { }

    public static void login(User user, Integer studentId, Integer teacherId, Integer adminId) {
        Session.currentUser = user;
        Session.studentId = studentId;
        Session.teacherId = teacherId;
        Session.adminId = adminId;
    }

    public static void logout() {
        currentUser = null;
        studentId = null;
        teacherId = null;
        adminId = null;
    }

    public static User getCurrentUser() { return currentUser; }
    public static Integer getStudentId() { return studentId; }
    public static Integer getTeacherId() { return teacherId; }
    public static Integer getAdminId() { return adminId; }

    public static boolean isLoggedIn() { return currentUser != null; }
}
