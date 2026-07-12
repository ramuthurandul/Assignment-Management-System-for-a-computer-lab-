package com.ams.model;

import java.sql.Timestamp;

/** Matches the `reports` table. */
public class Report {
    private int reportId;
    private String type;
    private int generatedBy;
    private Timestamp generatedOn;
    private String filePath;

    public Report() { }

    public int getReportId() { return reportId; }
    public void setReportId(int reportId) { this.reportId = reportId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(int generatedBy) { this.generatedBy = generatedBy; }

    public Timestamp getGeneratedOn() { return generatedOn; }
    public void setGeneratedOn(Timestamp generatedOn) { this.generatedOn = generatedOn; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}
