package com.ams.dao;

import com.ams.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Manages the Teacher <-> Subject "teaches" M:N relationship. */
public class TeachingDAO {

    /** Simple row for listing current teacher-subject assignments in the admin UI. */
    public static class Row {
        public int teacherId;
        public int subjectId;
        public String teacherName;
        public String subjectLabel;
    }

    public List<Row> findAll() throws SQLException {
        String sql = "SELECT ta.teacher_id, ta.subject_id, u.full_name AS teacher_name, " +
                     "       s.subject_code, s.subject_name, c.class_name " +
                     "FROM teaching_assignments ta " +
                     "JOIN teachers t ON t.teacher_id = ta.teacher_id " +
                     "JOIN users u ON u.user_id = t.user_id " +
                     "JOIN subjects s ON s.subject_id = ta.subject_id " +
                     "JOIN classes c ON c.class_id = s.class_id " +
                     "ORDER BY u.full_name, s.subject_name";
        List<Row> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Row row = new Row();
                row.teacherId = rs.getInt("teacher_id");
                row.subjectId = rs.getInt("subject_id");
                row.teacherName = rs.getString("teacher_name");
                row.subjectLabel = rs.getString("subject_code") + " - " + rs.getString("subject_name") +
                    " (" + rs.getString("class_name") + ")";
                list.add(row);
            }
        }
        return list;
    }

    public void assign(int teacherId, int subjectId) throws SQLException {
        String sql = "INSERT IGNORE INTO teaching_assignments (teacher_id, subject_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ps.setInt(2, subjectId);
            ps.executeUpdate();
        }
    }

    public void unassign(int teacherId, int subjectId) throws SQLException {
        String sql = "DELETE FROM teaching_assignments WHERE teacher_id = ? AND subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ps.setInt(2, subjectId);
            ps.executeUpdate();
        }
    }

    public boolean teaches(int teacherId, int subjectId) throws SQLException {
        String sql = "SELECT 1 FROM teaching_assignments WHERE teacher_id = ? AND subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
