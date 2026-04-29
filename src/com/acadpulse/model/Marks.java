package com.acadpulse.model;

/**
 * Marks.java - Represents one exam/assessment result.
 *
 * One record = one student's marks in one subject for one exam.
 *
 * EXAM TYPES: MIDTERM, FINAL, ASSIGNMENT, QUIZ, PRACTICAL
 *
 * EXAMPLE:
 *  Student: Priya (id=2), Subject: Physics (id=2),
 *  Exam: MIDTERM, Marks: 78 / 100, Date: 2024-02-10
 *
 * GRADE CALCULATION (automatic from percentage):
 *  90-100  → A+
 *  80-89   → A
 *  70-79   → B+
 *  60-69   → B
 *  50-59   → C
 *  40-49   → D
 *  < 40    → F
 */
public class Marks {
    private int    id;
    private int    studentId;       // FK → students.id
    private int    subjectId;       // FK → subjects.id
    private String examType;        // MIDTERM, FINAL, ASSIGNMENT, QUIZ, PRACTICAL
    private double marksObtained;   // Score the student got
    private double totalMarks;      // Maximum possible score
    private String examDate;        // Format: YYYY-MM-DD

    // Extra display fields (filled via JOIN, not stored in marks table)
    private String studentName;
    private String subjectName;
    private String studentIdCode;

    // Default constructor
    public Marks() {}

    // Constructor for creating a new record
    public Marks(int studentId, int subjectId, String examType, double marksObtained, double totalMarks) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.examType = examType;
        this.marksObtained = marksObtained;
        this.totalMarks = totalMarks;
    }

    // ─── Getters ───────────────────────────────────
    public int    getId()             { return id; }
    public int    getStudentId()      { return studentId; }
    public int    getSubjectId()      { return subjectId; }
    public String getExamType()       { return examType; }
    public double getMarksObtained()  { return marksObtained; }
    public double getTotalMarks()     { return totalMarks; }
    public String getExamDate()       { return examDate; }
    public String getStudentName()    { return studentName; }
    public String getSubjectName()    { return subjectName; }
    public String getStudentIdCode()  { return studentIdCode; }

    // ─── Setters ───────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setStudentId(int studentId)         { this.studentId = studentId; }
    public void setSubjectId(int subjectId)         { this.subjectId = subjectId; }
    public void setExamType(String examType)        { this.examType = examType; }
    public void setMarksObtained(double marks)      { this.marksObtained = marks; }
    public void setTotalMarks(double total)         { this.totalMarks = total; }
    public void setExamDate(String date)            { this.examDate = date; }
    public void setStudentName(String name)         { this.studentName = name; }
    public void setSubjectName(String name)         { this.subjectName = name; }
    public void setStudentIdCode(String code)       { this.studentIdCode = code; }

    // ─── Calculated Fields ────────────────────────

    /**
     * Returns percentage: (marksObtained / totalMarks) * 100
     */
    public double getPercentage() {
        return totalMarks > 0 ? (marksObtained / totalMarks) * 100.0 : 0.0;
    }

    /**
     * Returns letter grade based on percentage.
     */
    public String getGrade() {
        double pct = getPercentage();
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B+";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C";
        if (pct >= 40) return "D";
        return "F";
    }

    @Override
    public String toString() {
        return studentName + " | " + subjectName + " | " + examType +
               " | " + marksObtained + "/" + totalMarks + " (" + getGrade() + ")";
    }
}
