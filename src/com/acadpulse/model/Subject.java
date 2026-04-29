package com.acadpulse.model;

/**
 * Subject.java - Represents an academic subject/course.
 *
 * Examples:
 *  Mathematics  | MATH101 | Class 10
 *  Physics      | PHY101  | Class 10
 *  Chemistry    | CHEM201 | Class 11
 */
public class Subject {
    private int    id;
    private String subjectName;
    private String subjectCode;   // Unique code like MATH101
    private String className;     // Which class this subject belongs to

    // Default constructor
    public Subject() {}

    // Full constructor
    public Subject(int id, String subjectName, String subjectCode, String className) {
        this.id = id;
        this.subjectName = subjectName;
        this.subjectCode = subjectCode;
        this.className = className;
    }

    // ─── Getters ───────────────────────────────────
    public int    getId()          { return id; }
    public String getSubjectName() { return subjectName; }
    public String getSubjectCode() { return subjectCode; }
    public String getClassName()   { return className; }

    // ─── Setters ───────────────────────────────────
    public void setId(int id)                    { this.id = id; }
    public void setSubjectName(String name)      { this.subjectName = name; }
    public void setSubjectCode(String code)      { this.subjectCode = code; }
    public void setClassName(String className)   { this.className = className; }

    // Used by JComboBox to show subject in dropdown
    @Override
    public String toString() {
        return subjectName + " (" + subjectCode + ")";
    }
}
