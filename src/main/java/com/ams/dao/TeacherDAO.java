package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.Teacher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {

    private static final String BASE_SELECT =
        "SELECT t.teacher_id, t.user_id, t.class_id, c.class_name, " +
        "       u.full_name, u.username, u.email " +
        "FROM teachers t " +
        "JOIN users u ON u.user_id = t.user_id " +
        "LEFT JOIN classes c ON c.class_id = t.class_id ";

    public List<Teacher> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY u.full_name";
        List<Teacher> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Teacher findById(int teacherId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.teacher_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Teacher findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(int userId, Integer classId) throws SQLException {
        String sql = "INSERT INTO teachers (user_id, class_id) VALUES (?, ?)";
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

    private Teacher map(ResultSet rs) throws SQLException {
        Teacher t = new Teacher();
        t.setTeacherId(rs.getInt("teacher_id"));
        t.setUserId(rs.getInt("user_id"));
        int classId = rs.getInt("class_id");
        t.setClassId(rs.wasNull() ? null : classId);
        t.setClassName(rs.getString("class_name"));
        t.setFullName(rs.getString("full_name"));
        t.setUsername(rs.getString("username"));
        t.setEmail(rs.getString("email"));
        return t;
    }
}
