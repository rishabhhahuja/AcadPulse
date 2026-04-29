package com.acadpulse.dao;

import com.acadpulse.db.DBConnection;
import com.acadpulse.model.Attendance;

import java.sql.*;
import java.util.*;

/**
 * AttendanceDAO.java - Database operations for Attendance table.
 *
 * FIX: All PreparedStatements and ResultSets now use try-with-resources
 * to prevent resource leaks.
 */
public class AttendanceDAO {

    public boolean markAttendance(Attendance a) {
        String sql = "INSERT OR REPLACE INTO attendance " +
                     "(student_id, subject_id, date, status, marked_by) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, a.getStudentId());
            ps.setInt(2, a.getSubjectId());
            ps.setString(3, a.getDate());
            ps.setString(4, a.getStatus());
            ps.setInt(5, a.getMarkedBy());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] MarkAttendance error: " + e.getMessage());
            return false;
        }
    }

    public List<Attendance> getAttendanceByDateAndSubject(String date, int subjectId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, s.name AS student_name, s.student_id AS student_code, " +
                     "sub.subject_name FROM attendance a " +
                     "JOIN students s ON a.student_id = s.id " +
                     "JOIN subjects sub ON a.subject_id = sub.id " +
                     "WHERE a.date = ? AND a.subject_id = ? ORDER BY s.name";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, date);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] GetByDateAndSubject error: " + e.getMessage());
        }
        return list;
    }

    public List<Attendance> getStudentSubjectAttendance(int studentId, int subjectId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, s.name AS student_name, s.student_id AS student_code, " +
                     "sub.subject_name FROM attendance a " +
                     "JOIN students s ON a.student_id = s.id " +
                     "JOIN subjects sub ON a.subject_id = sub.id " +
                     "WHERE a.student_id = ? AND a.subject_id = ? ORDER BY a.date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] GetStudentSubjectAttendance error: " + e.getMessage());
        }
        return list;
    }

    public double getAttendancePercentage(int studentId, int subjectId) {
        String sql = "SELECT " +
                     "COUNT(*) AS total, " +
                     "SUM(CASE WHEN status IN ('PRESENT','LATE') THEN 1 ELSE 0 END) AS present " +
                     "FROM attendance WHERE student_id = ? AND subject_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total   = rs.getInt("total");
                    int present = rs.getInt("present");
                    return total > 0 ? (present * 100.0 / total) : 0.0;
                }
            }
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] GetPercentage error: " + e.getMessage());
        }
        return 0.0;
    }

    public Map<Integer, Double> getAttendancePercentageBySubject(int studentId) {
        Map<Integer, Double> map = new LinkedHashMap<>();
        String sql = "SELECT subject_id, COUNT(*) AS total, " +
                     "SUM(CASE WHEN status IN ('PRESENT','LATE') THEN 1 ELSE 0 END) AS present " +
                     "FROM attendance WHERE student_id = ? GROUP BY subject_id";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int subId   = rs.getInt("subject_id");
                    int total   = rs.getInt("total");
                    int present = rs.getInt("present");
                    map.put(subId, total > 0 ? (present * 100.0 / total) : 0.0);
                }
            }
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] GetBySubject error: " + e.getMessage());
        }
        return map;
    }

    public int getTotalRecordsCount() {
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM attendance")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] TotalRecordsCount error: " + e.getMessage());
        }
        return 0;
    }

    public int getTodayAbsentCount() {
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("SELECT COUNT(*) FROM attendance WHERE date = date('now') AND status='ABSENT'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[AttendanceDAO] TodayAbsentCount error: " + e.getMessage());
        }
        return 0;
    }

    private Attendance mapRow(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setId(rs.getInt("id"));
        a.setStudentId(rs.getInt("student_id"));
        a.setSubjectId(rs.getInt("subject_id"));
        a.setDate(rs.getString("date"));
        a.setStatus(rs.getString("status"));
        try { a.setStudentName(rs.getString("student_name")); } catch (SQLException ex) {}
        try { a.setSubjectName(rs.getString("subject_name")); } catch (SQLException ex) {}
        try { a.setStudentIdCode(rs.getString("student_code")); } catch (SQLException ex) {}
        return a;
    }
}
