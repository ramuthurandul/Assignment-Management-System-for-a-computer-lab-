package com.ams.dao;

import com.ams.db.DBConnection;

import java.sql.*;

/** Manages the Student <-> Subject "Enrolls" M:N relationship. */
public class EnrollmentDAO {

    public void enroll(int studentId, int subjectId) throws SQLException {
        String sql = "INSERT IGNORE INTO enrollments (student_id, subject_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.executeUpdate();
        }
    }

    public void unenroll(int studentId, int subjectId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.executeUpdate();
        }
    }

    public boolean isEnrolled(int studentId, int subjectId) throws SQLException {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
