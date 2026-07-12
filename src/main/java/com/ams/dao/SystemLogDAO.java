package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.SystemLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SystemLogDAO {

    public void log(Integer userId, String action) {
        // Logging failures should never crash the app - swallow and print.
        String sql = "INSERT INTO system_logs (user_id, action) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (userId != null) ps.setInt(1, userId); else ps.setNull(1, Types.INTEGER);
            ps.setString(2, action);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to write system log: " + e.getMessage());
        }
    }

    public List<SystemLog> findRecent(int limit) throws SQLException {
        String sql = "SELECT l.*, u.full_name AS performed_by FROM system_logs l " +
                     "LEFT JOIN users u ON u.user_id = l.user_id " +
                     "ORDER BY l.timestamp DESC LIMIT ?";
        List<SystemLog> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SystemLog log = new SystemLog();
                    log.setLogId(rs.getInt("log_id"));
                    int uid = rs.getInt("user_id");
                    log.setUserId(rs.wasNull() ? null : uid);
                    log.setAction(rs.getString("action"));
                    log.setTimestamp(rs.getTimestamp("timestamp"));
                    log.setPerformedBy(rs.getString("performed_by"));
                    list.add(log);
                }
            }
        }
        return list;
    }
}
