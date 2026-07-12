package com.ams.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** Matches the `submissions` table, plus convenience join fields. */
public class Submission {
    private int submissionId;
    private int assignmentId;
    private int studentId;
    private Timestamp submissionDate;
    private String submissionPath;
    private String description;
    private BigDecimal marks;
    private String feedback;
    private String checkedFilePath;
    private String status; // submitted | late | graded | resubmitted

    // convenience fields from joins
    private String assignmentTitle;
    private String studentName;
    private BigDecimal maxMarks;

    public Submission() { }

    public int getSubmissionId() { return submissionId; }
    public void setSubmissionId(int submissionId) { this.submissionId = submissionId; }

    public int getAssignmentId() { return assignmentId; }
    public void setAssignmentId(int assignmentId) { this.assignmentId = assignmentId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public Timestamp getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(Timestamp submissionDate) { this.submissionDate = submissionDate; }

    public String getSubmissionPath() { return submissionPath; }
    public void setSubmissionPath(String submissionPath) { this.submissionPath = submissionPath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getMarks() { return marks; }
    public void setMarks(BigDecimal marks) { this.marks = marks; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public String getCheckedFilePath() { return checkedFilePath; }
    public void setCheckedFilePath(String checkedFilePath) { this.checkedFilePath = checkedFilePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignmentTitle() { return assignmentTitle; }
    public void setAssignmentTitle(String assignmentTitle) { this.assignmentTitle = assignmentTitle; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public BigDecimal getMaxMarks() { return maxMarks; }
    public void setMaxMarks(BigDecimal maxMarks) { this.maxMarks = maxMarks; }
}
