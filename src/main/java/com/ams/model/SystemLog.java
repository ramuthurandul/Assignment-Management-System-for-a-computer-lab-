package com.ams.model;

import java.sql.Timestamp;

/** Matches the `system_logs` table. */
public class SystemLog {
    private int logId;
    private Integer userId;
    private String action;
    private Timestamp timestamp;
    private String performedBy; // convenience join field

    public SystemLog() { }

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
}
