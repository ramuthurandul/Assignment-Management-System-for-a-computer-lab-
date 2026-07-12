package com.ams.dao;

import com.ams.db.DBConnection;
import com.ams.model.Submission;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubmissionDAO {

    private static final String BASE_SELECT =
        "SELECT sub.*, asg.title AS assignment_title, asg.max_marks, u.full_name AS student_name " +
        "FROM submissions sub " +
        "JOIN assignments asg ON asg.assignment_id = sub.assignment_id " +
        "JOIN students st ON st.student_id = sub.student_id " +
        "JOIN users u ON u.user_id = st.user_id ";

    public List<Submission> findByAssignment(int assignmentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE sub.assignment_id = ? ORDER BY sub.submission_date";
        List<Submission> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Submission> findByStudent(int studentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE sub.student_id = ? ORDER BY sub.submission_date DESC";
        List<Submission> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** All submissions for assignments created by a given teacher (for "view student submissions"). */
    public List<Submission> findByTeacher(int teacherId) throws SQLException {
        String sql = BASE_SELECT + "WHERE asg.teacher_id = ? ORDER BY sub.submission_date DESC";
        List<Submission> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Submission findByAssignmentAndStudent(int assignmentId, int studentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE sub.assignment_id = ? AND sub.student_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Upsert: create the submission, or update the file/description if one already exists (resubmission). */
    public void upload(int assignmentId, int studentId, String submissionPath, String description, boolean isLate) throws SQLException {
        Submission existing = findByAssignmentAndStudent(assignmentId, studentId);
        if (existing == null) {
            String sql = "INSERT INTO submissions (assignment_id, student_id, submission_path, description, status) " +
                         "VALUES (?, ?, ?, ?, ?)";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, assignmentId);
                ps.setInt(2, studentId);
                ps.setString(3, submissionPath);
                ps.setString(4, description);
                ps.setString(5, isLate ? "late" : "submitted");
                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE submissions SET submission_path = ?, description = ?, status = ?, " +
                         "submission_date = CURRENT_TIMESTAMP WHERE submission_id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, submissionPath);
                ps.setString(2, description);
                ps.setString(3, "resubmitted");
                ps.setInt(4, existing.getSubmissionId());
                ps.executeUpdate();
            }
        }
    }

    public void grade(int submissionId, java.math.BigDecimal marks, String feedback, String checkedFilePath) throws SQLException {
        String sql = "UPDATE submissions SET marks = ?, feedback = ?, checked_file_path = ?, status = 'graded' " +
                     "WHERE submission_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, marks);
            ps.setString(2, feedback);
            ps.setString(3, checkedFilePath);
            ps.setInt(4, submissionId);
            ps.executeUpdate();
        }
    }

    private Submission map(ResultSet rs) throws SQLException {
        Submission s = new Submission();
        s.setSubmissionId(rs.getInt("submission_id"));
        s.setAssignmentId(rs.getInt("assignment_id"));
        s.setStudentId(rs.getInt("student_id"));
        s.setSubmissionDate(rs.getTimestamp("submission_date"));
        s.setSubmissionPath(rs.getString("submission_path"));
        s.setDescription(rs.getString("description"));
        s.setMarks(rs.getBigDecimal("marks"));
        s.setFeedback(rs.getString("feedback"));
        s.setCheckedFilePath(rs.getString("checked_file_path"));
        s.setStatus(rs.getString("status"));
        s.setAssignmentTitle(rs.getString("assignment_title"));
        s.setStudentName(rs.getString("student_name"));
        s.setMaxMarks(rs.getBigDecimal("max_marks"));
        return s;
    }
}
