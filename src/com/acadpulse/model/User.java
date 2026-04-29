package com.acadpulse.model;

/**
 * User.java - Represents a system login account.
 * Roles: ADMIN (full access), TEACHER (class management), STUDENT (self-service)
 */
public class User {
    private int    id;
    private String username;
    private String password;
    private String role;         // "ADMIN", "TEACHER", or "STUDENT"
    private String fullName;
    private int    studentDbId;  // for STUDENT role: foreign key → students.id

    public User() {}

    public User(int id, String username, String role, String fullName) {
        this.id          = id;
        this.username    = username;
        this.role        = role;
        this.fullName    = fullName;
        this.studentDbId = 0;
    }

    // ─── Getters ────────────────────────────────────────────────
    public int    getId()          { return id; }
    public String getUsername()    { return username; }
    public String getPassword()    { return password; }
    public String getRole()        { return role; }
    public String getFullName()    { return fullName; }
    public int    getStudentDbId() { return studentDbId; }

    // ─── Setters ────────────────────────────────────────────────
    public void setId(int id)                   { this.id = id; }
    public void setUsername(String u)           { this.username = u; }
    public void setPassword(String p)           { this.password = p; }
    public void setRole(String role)            { this.role = role; }
    public void setFullName(String name)        { this.fullName = name; }
    public void setStudentDbId(int studentDbId) { this.studentDbId = studentDbId; }

    // ─── Role Helpers ────────────────────────────────────────────
    public boolean isAdmin()   { return "ADMIN".equalsIgnoreCase(role); }
    public boolean isTeacher() { return "TEACHER".equalsIgnoreCase(role); }
    public boolean isStudent() { return "STUDENT".equalsIgnoreCase(role); }

    /** Returns a user-friendly label for the role. */
    public String getRoleLabel() {
        return switch (role == null ? "" : role.toUpperCase()) {
            case "ADMIN"   -> "Administrator";
            case "TEACHER" -> "Faculty";
            case "STUDENT" -> "Student";
            default        -> role;
        };
    }

    @Override
    public String toString() {
        return fullName + " (" + getRoleLabel() + ")";
    }
}
