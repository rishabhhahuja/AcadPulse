package com.acadpulse.model;

/**
 * Attendance.java - Represents one attendance record.
 *
 * One record = one student's attendance for one subject on one date.
 *
 * STATUS OPTIONS:
 *  PRESENT  - Student was in class
 *  ABSENT   - Student did not attend
 *  LATE     - Student arrived late (still counted partially)
 *
 * EXAMPLE:
 *  Student: Rahul (id=1), Subject: Math (id=1), Date: 2024-01-15, Status: PRESENT
 */
public class Attendance {
    private int    id;
    private int    studentId;    // FK → students.id
    private int    subjectId;    // FK → subjects.id
    private String date;         // Format: YYYY-MM-DD
    private String status;       // PRESENT, ABSENT, or LATE
    private int    markedBy;     // FK → users.id (who marked the attendance)

    // Extra fields for display purposes (not stored, filled via JOIN)
    private String studentName;
    private String subjectName;
    private String studentIdCode; // e.g., STU001

    // Default constructor
    public Attendance() {}

    // Constructor for creating a new record
    public Attendance(int studentId, int subjectId, String date, String status) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.date = date;
        this.status = status;
    }

    // ─── Getters ───────────────────────────────────
    public int    getId()           { return id; }
    public int    getStudentId()    { return studentId; }
    public int    getSubjectId()    { return subjectId; }
    public String getDate()         { return date; }
    public String getStatus()       { return status; }
    public int    getMarkedBy()     { return markedBy; }
    public String getStudentName()  { return studentName; }
    public String getSubjectName()  { return subjectName; }
    public String getStudentIdCode(){ return studentIdCode; }

    // ─── Setters ───────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setStudentId(int studentId)         { this.studentId = studentId; }
    public void setSubjectId(int subjectId)         { this.subjectId = subjectId; }
    public void setDate(String date)                { this.date = date; }
    public void setStatus(String status)            { this.status = status; }
    public void setMarkedBy(int markedBy)           { this.markedBy = markedBy; }
    public void setStudentName(String name)         { this.studentName = name; }
    public void setSubjectName(String name)         { this.subjectName = name; }
    public void setStudentIdCode(String code)       { this.studentIdCode = code; }

    // Helper: is student present?
    public boolean isPresent() {
        return "PRESENT".equalsIgnoreCase(status) || "LATE".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return studentName + " | " + date + " | " + status;
    }
}
