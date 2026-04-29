package com.acadpulse.service;

import com.acadpulse.dao.StudentDAO;
import com.acadpulse.model.Student;
import com.acadpulse.util.ValidationUtil;

import java.util.List;

/**
 * StudentService.java - Business logic for student management.
 *
 * Responsibilities:
 *  - Input validation before saving to DB
 *  - Auto-generate student IDs
 *  - Delegate CRUD to StudentDAO
 */
public class StudentService {

    private final StudentDAO studentDAO = new StudentDAO();

    /**
     * Validates and adds a new student.
     * Automatically generates the student ID (e.g., STU005).
     *
     * @param student Student object with all fields set (except id and studentId)
     * @return null on success, error message string on failure
     */
    public String addStudent(Student student) {
        String error = validateStudent(student);
        if (error != null) return error;

        // Auto-generate unique student ID
        student.setStudentId(studentDAO.generateNextStudentId());

        boolean result = studentDAO.addStudent(student);
        return result ? null : "Database error: Failed to save student.";
    }

    /**
     * Validates and updates an existing student.
     * @return null on success, error message on failure
     */
    public String updateStudent(Student student) {
        if (student.getId() <= 0) return "Invalid student ID.";
        String error = validateStudent(student);
        if (error != null) return error;

        boolean result = studentDAO.updateStudent(student);
        return result ? null : "Database error: Failed to update student.";
    }

    /**
     * Deletes a student by database ID.
     * (Cascades to attendance and marks records)
     * @return null on success, error message on failure
     */
    public String deleteStudent(int id) {
        if (id <= 0) return "Invalid student ID.";
        boolean result = studentDAO.deleteStudent(id);
        return result ? null : "Failed to delete student.";
    }

    public List<Student> getAllStudents()                       { return studentDAO.getAllStudents(); }
    public List<Student> getStudentsByClass(String cls)        { return studentDAO.getStudentsByClass(cls); }
    public List<Student> searchStudents(String keyword)        { return studentDAO.searchStudents(keyword); }
    public Student       getStudentById(int id)                { return studentDAO.getStudentById(id); }
    public List<String>  getDistinctClasses()                  { return studentDAO.getDistinctClasses(); }
    public int           getTotalStudentCount()                 { return studentDAO.getTotalStudentCount(); }

    // ─── Private Validation ──────────────────────────────────────────────────

    /**
     * Validates all required student fields.
     * Returns error message or null if everything is valid.
     */
    private String validateStudent(Student s) {
        if (s.getName() == null || s.getName().trim().isEmpty()) {
            return "Student name is required.";
        }
        if (s.getName().trim().length() < 2) {
            return "Student name must be at least 2 characters.";
        }
        if (s.getClassName() == null || s.getClassName().trim().isEmpty()) {
            return "Class name is required.";
        }
        if (s.getSection() == null || s.getSection().trim().isEmpty()) {
            return "Section is required.";
        }
        // Email is optional, but if provided must be valid
        if (s.getEmail() != null && !s.getEmail().trim().isEmpty()) {
            if (!ValidationUtil.isValidEmail(s.getEmail())) {
                return "Invalid email address format.";
            }
        }
        // Phone is optional, but if provided must be valid
        if (s.getPhone() != null && !s.getPhone().trim().isEmpty()) {
            if (!ValidationUtil.isValidPhone(s.getPhone())) {
                return "Phone must be 10 digits.";
            }
        }
        return null; // All valid
    }
}
