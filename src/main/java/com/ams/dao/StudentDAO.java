package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    private static final String BASE_SELECT =
        "SELECT s.student_id, s.user_id, s.class_id, c.class_name, " +
        "       u.full_name, u.username, u.email " +
        "FROM students s " +
        "JOIN users u ON u.user_id = s.user_id " +
        "LEFT JOIN classes c ON c.class_id = s.class_id ";

    public List<Student> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY u.full_name";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Student findById(int studentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE s.student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Student findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE s.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Student> findBySubject(int subjectId) throws SQLException {
        String sql = BASE_SELECT +
            "JOIN enrollments e ON e.student_id = s.student_id " +
            "WHERE e.subject_id = ? ORDER BY u.full_name";
        List<Student> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(int userId, Integer classId) throws SQLException {
        String sql = "INSERT INTO students (user_id, class_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            if (classId != null) ps.setInt(2, classId); else ps.setNull(2, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void updateClass(int studentId, Integer classId) throws SQLException {
        String sql = "UPDATE students SET class_id = ? WHERE student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (classId != null) ps.setInt(1, classId); else ps.setNull(1, Types.INTEGER);
            ps.setInt(2, studentId);
            ps.executeUpdate();
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setUserId(rs.getInt("user_id"));
        int classId = rs.getInt("class_id");
        s.setClassId(rs.wasNull() ? null : classId);
        s.setClassName(rs.getString("class_name"));
        s.setFullName(rs.getString("full_name"));
        s.setUsername(rs.getString("username"));
        s.setEmail(rs.getString("email"));
        return s;
    }
}
