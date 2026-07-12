package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.ClassRoom;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassDAO {

    public List<ClassRoom> findAll() throws SQLException {
        String sql = "SELECT * FROM classes ORDER BY class_name";
        List<ClassRoom> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ClassRoom(rs.getInt("class_id"), rs.getString("class_name")));
            }
        }
        return list;
    }

    public int insert(String className) throws SQLException {
        String sql = "INSERT INTO classes (class_name) VALUES (?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, className);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void update(int classId, String className) throws SQLException {
        String sql = "UPDATE classes SET class_name = ? WHERE class_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, className);
            ps.setInt(2, classId);
            ps.executeUpdate();
        }
    }

    public void delete(int classId) throws SQLException {
        String sql = "DELETE FROM classes WHERE class_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, classId);
            ps.executeUpdate();
        }
    }
}
