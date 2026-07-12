package com.ams.model;

/** Matches the `classes` table. Named ClassRoom to avoid clashing with java.lang.Class. */
public class ClassRoom {
    private int classId;
    private String className;

    public ClassRoom() { }

    public ClassRoom(int classId, String className) {
        this.classId = classId;
        this.className = className;
    }

    public int getClassId() { return classId; }
    public void setClassId(int classId) { this.classId = classId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    @Override
    public String toString() { return className; }
}
