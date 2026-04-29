package com.acadpulse.service;

import com.acadpulse.dao.MarksDAO;
import com.acadpulse.model.Marks;

import java.util.List;
import java.util.Map;

/**
 * MarksService.java - Business logic for marks/grades.
 *
 * Validates exam entries and provides analytics
 * like subject averages and performance trends.
 */
public class MarksService {

    private final MarksDAO marksDAO = new MarksDAO();

    /**
     * Validates and saves a new marks record.
     * @return null on success, error message on failure
     */
    public String addMarks(Marks marks) {
        // Validation rules
        if (marks.getStudentId() <= 0) return "Invalid student selected.";
        if (marks.getSubjectId() <= 0)  return "Invalid subject selected.";
        if (marks.getExamType() == null || marks.getExamType().trim().isEmpty()) {
            return "Exam type is required.";
        }
        if (marks.getTotalMarks() <= 0) {
            return "Total marks must be greater than 0.";
        }
        if (marks.getMarksObtained() < 0) {
            return "Marks obtained cannot be negative.";
        }
        if (marks.getMarksObtained() > marks.getTotalMarks()) {
            return "Marks obtained (" + marks.getMarksObtained() +
                   ") cannot exceed total marks (" + marks.getTotalMarks() + ").";
        }

        boolean result = marksDAO.addMarks(marks);
        return result ? null : "Database error: Failed to save marks.";
    }

    /**
     * Updates an existing marks record.
     */
    public String updateMarks(Marks marks) {
        if (marks.getId() <= 0) return "Invalid marks record.";
        if (marks.getMarksObtained() > marks.getTotalMarks()) {
            return "Marks obtained cannot exceed total marks.";
        }
        boolean result = marksDAO.updateMarks(marks);
        return result ? null : "Failed to update marks.";
    }

    /**
     * Deletes a marks record.
     */
    public boolean deleteMarks(int id) {
        return marksDAO.deleteMarks(id);
    }

    /**
     * Returns all marks for a specific student (for their report card).
     */
    public List<Marks> getMarksByStudent(int studentId) {
        return marksDAO.getMarksByStudent(studentId);
    }

    /**
     * Returns all marks in the system.
     */
    public List<Marks> getAllMarks() {
        return marksDAO.getAllMarks();
    }

    /**
     * Returns subject-wise average percentage for a student.
     * Used in analytics and report generation.
     * Example: {"Mathematics" → 82.5, "Physics" → 68.0}
     */
    public Map<String, Double> getSubjectAverageForStudent(int studentId) {
        return marksDAO.getSubjectAverageForStudent(studentId);
    }

    /**
     * Calculates the student's overall average across all subjects.
     * Returns 0.0 if no marks found.
     */
    public double getOverallAverage(int studentId) {
        Map<String, Double> avgMap = getSubjectAverageForStudent(studentId);
        if (avgMap.isEmpty()) return 0.0;
        return avgMap.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    /**
     * Determines overall letter grade based on average percentage.
     */
    public String getOverallGrade(int studentId) {
        double avg = getOverallAverage(studentId);
        if (avg >= 90) return "A+";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B+";
        if (avg >= 60) return "B";
        if (avg >= 50) return "C";
        if (avg >= 40) return "D";
        if (avg > 0)   return "F";
        return "N/A";
    }

    public int getTotalMarksCount() { return marksDAO.getTotalMarksCount(); }
}
