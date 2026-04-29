package com.acadpulse.service;

import com.acadpulse.dao.AttendanceDAO;
import com.acadpulse.model.Attendance;

import java.util.List;
import java.util.Map;

/**
 * AttendanceService.java - Business logic for attendance.
 *
 * Validates inputs and delegates to AttendanceDAO.
 * Also contains business rules like the 75% threshold alert.
 */
public class AttendanceService {

    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    // Minimum attendance percentage required (school policy)
    public static final double MINIMUM_ATTENDANCE = 75.0;

    /**
     * Marks/updates one student's attendance.
     * @return true on success, false on validation failure or DB error
     */
    public boolean markAttendance(Attendance attendance) {
        // Validation
        if (attendance.getStudentId() <= 0) return false;
        if (attendance.getSubjectId() <= 0)  return false;
        if (attendance.getDate() == null || attendance.getDate().trim().isEmpty()) return false;
        if (attendance.getStatus() == null)  return false;

        // Status must be one of: PRESENT, ABSENT, LATE
        String status = attendance.getStatus().toUpperCase();
        if (!status.equals("PRESENT") && !status.equals("ABSENT") && !status.equals("LATE")) {
            return false;
        }

        return attendanceDAO.markAttendance(attendance);
    }

    /**
     * Returns attendance records for a specific date and subject.
     */
    public List<Attendance> getAttendanceByDateAndSubject(String date, int subjectId) {
        return attendanceDAO.getAttendanceByDateAndSubject(date, subjectId);
    }

    /**
     * Returns attendance percentage for a student in a subject.
     * Example: 85.0 means the student attended 85% of classes.
     */
    public double getAttendancePercentage(int studentId, int subjectId) {
        return attendanceDAO.getAttendancePercentage(studentId, subjectId);
    }

    /**
     * Returns subject-wise attendance map for a student.
     * Map: subjectId → percentage
     */
    public Map<Integer, Double> getAttendanceBySubject(int studentId) {
        return attendanceDAO.getAttendancePercentageBySubject(studentId);
    }

    /**
     * Checks if a student's attendance is below the minimum threshold.
     * Used to generate attendance alerts.
     *
     * @param studentId the student
     * @param subjectId the subject
     * @return true if student is below minimum attendance (75%)
     */
    public boolean isAttendanceLow(int studentId, int subjectId) {
        double pct = getAttendancePercentage(studentId, subjectId);
        return pct > 0 && pct < MINIMUM_ATTENDANCE;
    }

    public int getTodayAbsentCount() { return attendanceDAO.getTodayAbsentCount(); }
}
