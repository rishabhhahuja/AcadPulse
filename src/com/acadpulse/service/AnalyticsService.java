package com.acadpulse.service;

import com.acadpulse.dao.AttendanceDAO;
import com.acadpulse.dao.MarksDAO;
import com.acadpulse.dao.StudentDAO;
import com.acadpulse.dao.SubjectDAO;
import com.acadpulse.model.Student;
import com.acadpulse.model.Subject;

import java.util.*;

/**
 * AnalyticsService.java - The Intelligence Engine of AcadPulse.
 *
 * This class performs smart analysis on student data:
 *
 *  1. Low attendance detection  → who is below 75%?
 *  2. Weak subject detection    → where does student score < 50%?
 *  3. Overall grade calculation → what's their combined performance?
 *  4. Class-wise performance    → how is each class doing overall?
 *  5. Attendance alerts         → generate warning messages
 *
 * PHASE 8 EXTRA FEATURES are implemented here.
 */
public class AnalyticsService {

    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final MarksDAO      marksDAO      = new MarksDAO();
    private final StudentDAO    studentDAO    = new StudentDAO();
    private final SubjectDAO    subjectDAO    = new SubjectDAO();

    // ─── 1. ATTENDANCE ANALYSIS ──────────────────────────────────────────────

    /**
     * Returns list of subjects where student has LOW attendance (below threshold).
     *
     * @param studentId  the student to check
     * @param threshold  minimum allowed percentage (usually 75.0)
     * @return list of subject names with their current attendance %
     *
     * Example output:
     *   ["Physics (68.0%)", "Chemistry (71.5%)"]
     */
    public List<String> getLowAttendanceSubjects(int studentId, double threshold) {
        List<String> lowSubjects = new ArrayList<>();
        Map<Integer, Double> attMap = attendanceDAO.getAttendancePercentageBySubject(studentId);

        for (Map.Entry<Integer, Double> entry : attMap.entrySet()) {
            if (entry.getValue() < threshold) {
                Subject sub = subjectDAO.getSubjectById(entry.getKey());
                if (sub != null) {
                    lowSubjects.add(sub.getSubjectName() +
                        " (" + String.format("%.1f", entry.getValue()) + "%)");
                }
            }
        }
        return lowSubjects;
    }

    /**
     * Returns overall attendance percentage across all subjects.
     * Average of all subject-wise percentages.
     */
    public double getOverallAttendance(int studentId) {
        Map<Integer, Double> attMap = attendanceDAO.getAttendancePercentageBySubject(studentId);
        if (attMap.isEmpty()) return 0.0;
        return attMap.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    // ─── 2. PERFORMANCE ANALYSIS ─────────────────────────────────────────────

    /**
     * Returns subjects where student's average marks are BELOW 50%.
     * These are "weak subjects" that need attention.
     *
     * Example output:
     *   ["Chemistry (42.5%)", "Physics (48.3%)"]
     */
    public List<String> getWeakSubjects(int studentId) {
        List<String> weakSubjects = new ArrayList<>();
        Map<String, Double> avgMap = marksDAO.getSubjectAverageForStudent(studentId);

        for (Map.Entry<String, Double> entry : avgMap.entrySet()) {
            if (entry.getValue() < 50.0) {
                weakSubjects.add(entry.getKey() +
                    " (" + String.format("%.1f", entry.getValue()) + "%)");
            }
        }
        return weakSubjects;
    }

    /**
     * Returns subjects where student has EXCELLENT performance (above 85%).
     * Useful for positive reinforcement in reports.
     */
    public List<String> getStrongSubjects(int studentId) {
        List<String> strongSubjects = new ArrayList<>();
        Map<String, Double> avgMap = marksDAO.getSubjectAverageForStudent(studentId);

        for (Map.Entry<String, Double> entry : avgMap.entrySet()) {
            if (entry.getValue() >= 85.0) {
                strongSubjects.add(entry.getKey() +
                    " (" + String.format("%.1f", entry.getValue()) + "%)");
            }
        }
        return strongSubjects;
    }

    /**
     * Calculates overall letter grade based on average marks across subjects.
     */
    public String getOverallGrade(int studentId) {
        Map<String, Double> avgMap = marksDAO.getSubjectAverageForStudent(studentId);
        if (avgMap.isEmpty()) return "N/A";

        double avg = avgMap.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        if (avg >= 90) return "A+";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B+";
        if (avg >= 60) return "B";
        if (avg >= 50) return "C";
        if (avg >= 40) return "D";
        return "F";
    }

    /**
     * Returns the average marks percentage across all subjects for a student.
     */
    public double getOverallPerformance(int studentId) {
        Map<String, Double> avgMap = marksDAO.getSubjectAverageForStudent(studentId);
        if (avgMap.isEmpty()) return 0.0;
        return avgMap.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    // ─── 3. CLASS-LEVEL ANALYTICS ────────────────────────────────────────────

    /**
     * Returns class-wise average performance map.
     * Used to draw bar charts comparing classes.
     *
     * Example: {"Class 10" → 74.5, "Class 11" → 68.2}
     */
    public Map<String, Double> getClassWisePerformance() {
        Map<String, Double> result = new LinkedHashMap<>();
        List<Student> students = studentDAO.getAllStudents();

        // Group averages by class
        Map<String, List<Double>> classAvgMap = new LinkedHashMap<>();
        for (Student s : students) {
            Map<String, Double> subAvg = marksDAO.getSubjectAverageForStudent(s.getId());
            if (!subAvg.isEmpty()) {
                double avg = subAvg.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                classAvgMap.computeIfAbsent(s.getClassName(), k -> new ArrayList<>()).add(avg);
            }
        }

        // Compute average per class
        for (Map.Entry<String, List<Double>> e : classAvgMap.entrySet()) {
            double classAvg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            result.put(e.getKey(), Math.round(classAvg * 10.0) / 10.0);
        }
        return result;
    }

    // ─── 4. ATTENDANCE ALERTS ────────────────────────────────────────────────

    /**
     * Generates alert messages for a student.
     * Returns a list of warning strings.
     *
     * ALERT TYPES:
     *  - Low attendance warning (< 75%)
     *  - Weak subject warning (< 50%)
     *  - Positive message if everything is good
     *
     * @param studentId the student to check
     * @return list of alert messages (may be empty if no issues)
     */
    public List<String> generateAlerts(int studentId) {
        List<String> alerts = new ArrayList<>();

        // Check attendance
        List<String> lowAtt = getLowAttendanceSubjects(studentId, 75.0);
        for (String s : lowAtt) {
            alerts.add("⚠ LOW ATTENDANCE: " + s + " — at risk of shortage!");
        }

        // Check marks
        List<String> weakSubs = getWeakSubjects(studentId);
        for (String s : weakSubs) {
            alerts.add("📉 WEAK SUBJECT: " + s + " — needs improvement.");
        }

        // Positive alerts
        List<String> strongSubs = getStrongSubjects(studentId);
        for (String s : strongSubs) {
            alerts.add("⭐ EXCELLENT: " + s + " — great performance!");
        }

        if (alerts.isEmpty()) {
            alerts.add("✅ All good! No critical issues found.");
        }
        return alerts;
    }

    // ─── 5. DASHBOARD STATS ──────────────────────────────────────────────────

    /**
     * Returns summary statistics for the dashboard home screen.
     * Map keys: "totalStudents", "totalClasses", "todayAbsent"
     */
    public Map<String, Integer> getDashboardStats() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("totalStudents", studentDAO.getTotalStudentCount());
        stats.put("totalClasses",  studentDAO.getDistinctClasses().size());
        stats.put("todayAbsent",   attendanceDAO.getTodayAbsentCount());
        stats.put("totalSubjects", subjectDAO.getAllSubjects().size());
        return stats;
    }

    /**
     * Returns subject-name → avg-percentage map for chart display.
     * Used in AnalyticsPanel to draw the performance bar chart.
     */
    public Map<String, Double> getSubjectWiseAverageForStudent(int studentId) {
        return marksDAO.getSubjectAverageForStudent(studentId);
    }

    /**
     * Returns subject-name → attendance-percentage map for chart display.
     */
    public Map<String, Double> getAttendanceMapWithNames(int studentId) {
        Map<String, Double> result = new LinkedHashMap<>();
        Map<Integer, Double> attMap = attendanceDAO.getAttendancePercentageBySubject(studentId);

        for (Map.Entry<Integer, Double> entry : attMap.entrySet()) {
            Subject sub = subjectDAO.getSubjectById(entry.getKey());
            if (sub != null) {
                result.put(sub.getSubjectName(), entry.getValue());
            }
        }
        return result;
    }
}
