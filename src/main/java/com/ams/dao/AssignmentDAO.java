package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.Assignment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {

    private static final String BASE_SELECT =
        "SELECT a.*, sub.subject_name, u.full_name AS teacher_name " +
        "FROM assignments a " +
        "JOIN subjects sub ON sub.subject_id = a.subject_id " +
        "JOIN teachers t ON t.teacher_id = a.teacher_id " +
        "JOIN users u ON u.user_id = t.user_id ";

    public List<Assignment> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY a.due_date";
        List<Assignment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Assignment findById(int assignmentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE a.assignment_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Assignment> findByTeacher(int teacherId) throws SQLException {
        String sql = BASE_SELECT + "WHERE a.teacher_id = ? ORDER BY a.due_date";
        List<Assignment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Assignments visible to a student: those in subjects they're enrolled in. */
    public List<Assignment> findByStudent(int studentId) throws SQLException {
        String sql = BASE_SELECT +
            "JOIN enrollments e ON e.subject_id = a.subject_id " +
            "WHERE e.student_id = ? ORDER BY a.due_date";
        List<Assignment> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Assignment a) throws SQLException {
        String sql = "INSERT INTO assignments (subject_id, teacher_id, title, description, due_date, file_path, max_marks) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getSubjectId());
            ps.setInt(2, a.getTeacherId());
            ps.setString(3, a.getTitle());
            ps.setString(4, a.getDescription());
            ps.setDate(5, a.getDueDate());
            ps.setString(6, a.getFilePath());
            ps.setBigDecimal(7, a.getMaxMarks());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void updateDescription(int assignmentId, String description) throws SQLException {
        String sql = "UPDATE assignments SET description = ? WHERE assignment_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, description);
            ps.setInt(2, assignmentId);
            ps.executeUpdate();
        }
    }

    public void updateFilePath(int assignmentId, String filePath) throws SQLException {
        String sql = "UPDATE assignments SET file_path = ? WHERE assignment_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filePath);
            ps.setInt(2, assignmentId);
            ps.executeUpdate();
        }
    }

    public void delete(int assignmentId) throws SQLException {
        String sql = "DELETE FROM assignments WHERE assignment_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            ps.executeUpdate();
        }
    }

    private Assignment map(ResultSet rs) throws SQLException {
        Assignment a = new Assignment();
        a.setAssignmentId(rs.getInt("assignment_id"));
        a.setSubjectId(rs.getInt("subject_id"));
        a.setTeacherId(rs.getInt("teacher_id"));
        a.setTitle(rs.getString("title"));
        a.setDescription(rs.getString("description"));
        a.setDueDate(rs.getDate("due_date"));
        a.setCreateDate(rs.getTimestamp("create_date"));
        a.setFilePath(rs.getString("file_path"));
        a.setMaxMarks(rs.getBigDecimal("max_marks"));
        a.setSubjectName(rs.getString("subject_name"));
        a.setTeacherName(rs.getString("teacher_name"));
        return a;
    }
}
