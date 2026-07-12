package com.ams.service;

import com.ams.dao.*;
import com.ams.model.*;
import com.ams.util.PasswordUtil;
import com.ams.util.Session;

import java.sql.SQLException;

/**
 * Handles login: verifies credentials, loads the role-specific record
 * (student/teacher/admin id) and stores everything in Session.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final AdminDAO adminDAO = new AdminDAO();
    private final SystemLogDAO logDAO = new SystemLogDAO();

    public enum Result { SUCCESS, BAD_CREDENTIALS, ACCOUNT_DISABLED, ERROR }

    public Result login(String username, String plainPassword) {
        try {
            User user = userDAO.findByUsername(username);
            if (user == null || !PasswordUtil.matches(plainPassword, user.getPasswordHash())) {
                return Result.BAD_CREDENTIALS;
            }
            if (!user.isActive()) {
                return Result.ACCOUNT_DISABLED;
            }

            Integer studentId = null, teacherId = null, adminId = null;
            switch (user.getRole()) {
                case "student" -> {
                    Student s = studentDAO.findByUserId(user.getUserId());
                    if (s != null) studentId = s.getStudentId();
                }
                case "teacher" -> {
                    Teacher t = teacherDAO.findByUserId(user.getUserId());
                    if (t != null) teacherId = t.getTeacherId();
                }
                case "admin" -> {
                    Admin a = adminDAO.findByUserId(user.getUserId());
                    if (a != null) adminId = a.getAdminId();
                }
            }

            Session.login(user, studentId, teacherId, adminId);
            logDAO.log(user.getUserId(), "Logged in");
            return Result.SUCCESS;
        } catch (SQLException e) {
            e.printStackTrace();
            return Result.ERROR;
        }
    }

    public void logout() {
        User u = Session.getCurrentUser();
        if (u != null) logDAO.log(u.getUserId(), "Logged out");
        Session.logout();
    }
}
