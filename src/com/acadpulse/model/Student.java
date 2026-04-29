package com.acadpulse.model;

/**
 * Student.java - Represents a student in the system.
 *
 * FIELDS:
 *  id             - Database primary key (auto-generated)
 *  studentId      - Human-readable ID like STU001, STU002
 *  name           - Full name
 *  email          - Email address (optional)
 *  phone          - Phone number (optional)
 *  className      - Which class e.g. "Class 10", "Class 11"
 *  section        - Section e.g. "A", "B", "C"
 *  enrollmentDate - Date of joining
 *  gender         - Male / Female / Other
 *  address        - Home address (optional)
 */
public class Student {
    private int    id;
    private String studentId;
    private String name;
    private String email;
    private String phone;
    private String className;
    private String section;
    private String enrollmentDate;
    private String gender;
    private String address;

    // Default constructor
    public Student() {}

    // Quick constructor for common fields
    public Student(String studentId, String name, String className, String section) {
        this.studentId = studentId;
        this.name = name;
        this.className = className;
        this.section = section;
    }

    // ─── Getters ───────────────────────────────────
    public int    getId()             { return id; }
    public String getStudentId()      { return studentId; }
    public String getName()           { return name; }
    public String getEmail()          { return email; }
    public String getPhone()          { return phone; }
    public String getClassName()      { return className; }
    public String getSection()        { return section; }
    public String getEnrollmentDate() { return enrollmentDate; }
    public String getGender()         { return gender; }
    public String getAddress()        { return address; }

    // ─── Setters ───────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setStudentId(String studentId)      { this.studentId = studentId; }
    public void setName(String name)                { this.name = name; }
    public void setEmail(String email)              { this.email = email; }
    public void setPhone(String phone)              { this.phone = phone; }
    public void setClassName(String className)      { this.className = className; }
    public void setSection(String section)          { this.section = section; }
    public void setEnrollmentDate(String date)      { this.enrollmentDate = date; }
    public void setGender(String gender)            { this.gender = gender; }
    public void setAddress(String address)          { this.address = address; }

    // Used by JComboBox to display student name
    @Override
    public String toString() {
        return name + " [" + studentId + "]";
    }
}
