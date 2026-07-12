package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.Subject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    private static final String BASE_SELECT =
        "SELECT s.*, c.class_name FROM subjects s JOIN classes c ON c.class_id = s.class_id ";

    public List<Subject> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY c.class_name, s.subject_name";
        List<Subject> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /** All subjects belonging to a given grade/class - used to enforce "same grade only" enrollment. */
    public List<Subject> findByClassId(int classId) throws SQLException {
        String sql = BASE_SELECT + "WHERE s.class_id = ? ORDER BY s.subject_name";
        List<Subject> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Subjects a given teacher teaches. */
    public List<Subject> findByTeacher(int teacherId) throws SQLException {
        String sql = BASE_SELECT +
                     "JOIN teaching_assignments ta ON ta.subject_id = s.subject_id " +
                     "WHERE ta.teacher_id = ? ORDER BY s.subject_name";
        List<Subject> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Subjects a given student is enrolled in. */
    public List<Subject> findByStudent(int studentId) throws SQLException {
        String sql = BASE_SELECT +
                     "JOIN enrollments e ON e.subject_id = s.subject_id " +
                     "WHERE e.student_id = ? ORDER BY s.subject_name";
        List<Subject> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Subject s) throws SQLException {
        String sql = "INSERT INTO subjects (class_id, subject_name, subject_code, description) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getClassId());
            ps.setString(2, s.getSubjectName());
            ps.setString(3, s.getSubjectCode());
            ps.setString(4, s.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void update(Subject s) throws SQLException {
        String sql = "UPDATE subjects SET class_id = ?, subject_name = ?, subject_code = ?, description = ? WHERE subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getClassId());
            ps.setString(2, s.getSubjectName());
            ps.setString(3, s.getSubjectCode());
            ps.setString(4, s.getDescription());
            ps.setInt(5, s.getSubjectId());
            ps.executeUpdate();
        }
    }

    public void delete(int subjectId) throws SQLException {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            ps.executeUpdate();
        }
    }

    private Subject map(ResultSet rs) throws SQLException {
        Subject s = new Subject();
        s.setSubjectId(rs.getInt("subject_id"));
        s.setClassId(rs.getInt("class_id"));
        s.setClassName(rs.getString("class_name"));
        s.setSubjectName(rs.getString("subject_name"));
        s.setSubjectCode(rs.getString("subject_code"));
        s.setDescription(rs.getString("description"));
        return s;
    }
}
