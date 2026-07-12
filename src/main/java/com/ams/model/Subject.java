package com.ams.model;

/** Matches the `subjects` table. */
public class Subject {
    private int subjectId;
    private int classId;
    private String className;  // convenience field from join
    private String subjectName;
    private String subjectCode;
    private String description;

    public Subject() { }

    public Subject(int subjectId, int classId, String subjectName, String subjectCode, String description) {
        this.subjectId = subjectId;
        this.classId = classId;
        this.subjectName = subjectName;
        this.subjectCode = subjectCode;
        this.description = description;
    }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public int getClassId() { return classId; }
    public void setClassId(int classId) { this.classId = classId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return subjectCode + " - " + subjectName + (className != null ? " (" + className + ")" : "");
    }
}
