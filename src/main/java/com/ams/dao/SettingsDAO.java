package com.ams.dao;

import com.ams.db.DBConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class SettingsDAO {

    public Map<String, String> findAll() throws SQLException {
        String sql = "SELECT setting_key, setting_value FROM settings ORDER BY setting_key";
        Map<String, String> map = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString("setting_key"), rs.getString("setting_value"));
        }
        return map;
    }

    public void set(String key, String value) throws SQLException {
        String sql = "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?) " +
                     "ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        }
    }
}
