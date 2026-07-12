package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.Admin;

import java.sql.*;

public class AdminDAO {

    private static final String BASE_SELECT =
        "SELECT a.admin_id, a.user_id, u.full_name, u.username, u.email " +
        "FROM admins a JOIN users u ON u.user_id = a.user_id ";

    public Admin findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE a.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(int userId) throws SQLException {
        String sql = "INSERT INTO admins (user_id) VALUES (?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private Admin map(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setAdminId(rs.getInt("admin_id"));
        a.setUserId(rs.getInt("user_id"));
        a.setFullName(rs.getString("full_name"));
        a.setUsername(rs.getString("username"));
        a.setEmail(rs.getString("email"));
        return a;
    }
}
