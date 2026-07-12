package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.Report;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public int insert(String type, int adminId, String filePath) throws SQLException {
        String sql = "INSERT INTO reports (type, generated_by, file_path) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, type);
            ps.setInt(2, adminId);
            ps.setString(3, filePath);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public List<Report> findAll() throws SQLException {
        String sql = "SELECT * FROM reports ORDER BY generated_on DESC";
        List<Report> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Report r = new Report();
                r.setReportId(rs.getInt("report_id"));
                r.setType(rs.getString("type"));
                r.setGeneratedBy(rs.getInt("generated_by"));
                r.setGeneratedOn(rs.getTimestamp("generated_on"));
                r.setFilePath(rs.getString("file_path"));
                list.add(r);
            }
        }
        return list;
    }

    // --- Aggregate queries used to build report content ---

    public int countStudents() throws SQLException { return count("students"); }
    public int countTeachers() throws SQLException { return count("teachers"); }
    public int countSubjects() throws SQLException { return count("subjects"); }
    public int countAssignments() throws SQLException { return count("assignments"); }
    public int countSubmissions() throws SQLException { return count("submissions"); }

    public int countUngradedSubmissions() throws SQLException {
        String sql = "SELECT COUNT(*) FROM submissions WHERE status != 'graded'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private int count(String table) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
