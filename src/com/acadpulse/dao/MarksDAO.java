package com.acadpulse.dao;

import com.acadpulse.db.DBConnection;
import com.acadpulse.model.Marks;

import java.sql.*;
import java.util.*;

/**
 * MarksDAO.java - Database operations for Marks table.
 * FIX: All statements now use try-with-resources.
 */
public class MarksDAO {

    public boolean addMarks(Marks marks) {
        String sql = "INSERT INTO marks (student_id, subject_id, exam_type, marks_obtained, total_marks, exam_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, marks.getStudentId());
            ps.setInt(2, marks.getSubjectId());
            ps.setString(3, marks.getExamType());
            ps.setDouble(4, marks.getMarksObtained());
            ps.setDouble(5, marks.getTotalMarks());
            ps.setString(6, marks.getExamDate() != null ? marks.getExamDate() : getCurrentDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MarksDAO] AddMarks error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateMarks(Marks marks) {
        String sql = "UPDATE marks SET marks_obtained=?, total_marks=?, exam_date=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setDouble(1, marks.getMarksObtained());
            ps.setDouble(2, marks.getTotalMarks());
            ps.setString(3, marks.getExamDate());
            ps.setInt(4, marks.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MarksDAO] UpdateMarks error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteMarks(int id) {
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("DELETE FROM marks WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MarksDAO] DeleteMarks error: " + e.getMessage());
            return false;
        }
    }

    public List<Marks> getMarksByStudent(int studentId) {
        List<Marks> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name AS student_name, s.student_id AS student_code, " +
                     "sub.subject_name FROM marks m " +
                     "JOIN students s ON m.student_id = s.id " +
                     "JOIN subjects sub ON m.subject_id = sub.id " +
                     "WHERE m.student_id = ? ORDER BY m.exam_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[MarksDAO] GetMarksByStudent error: " + e.getMessage());
        }
        return list;
    }

    public List<Marks> getAllMarks() {
        List<Marks> list = new ArrayList<>();
        String sql = "SELECT m.*, s.name AS student_name, s.student_id AS student_code, " +
                     "sub.subject_name FROM marks m " +
                     "JOIN students s ON m.student_id = s.id " +
                     "JOIN subjects sub ON m.subject_id = sub.id " +
                     "ORDER BY s.name, sub.subject_name, m.exam_date DESC";
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[MarksDAO] GetAllMarks error: " + e.getMessage());
        }
        return list;
    }

    public Map<String, Double> getSubjectAverageForStudent(int studentId) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT sub.subject_name, " +
                     "AVG(m.marks_obtained * 100.0 / m.total_marks) AS avg_pct " +
                     "FROM marks m JOIN subjects sub ON m.subject_id = sub.id " +
                     "WHERE m.student_id = ? GROUP BY m.subject_id " +
                     "ORDER BY sub.subject_name";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("subject_name"), rs.getDouble("avg_pct"));
                }
            }
        } catch (SQLException e) {
            System.err.println("[MarksDAO] GetSubjectAverage error: " + e.getMessage());
        }
        return map;
    }

    public int getTotalMarksCount() {
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM marks")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[MarksDAO] TotalMarksCount error: " + e.getMessage());
        }
        return 0;
    }

    private Marks mapRow(ResultSet rs) throws SQLException {
        Marks m = new Marks();
        m.setId(rs.getInt("id"));
        m.setStudentId(rs.getInt("student_id"));
        m.setSubjectId(rs.getInt("subject_id"));
        m.setExamType(rs.getString("exam_type"));
        m.setMarksObtained(rs.getDouble("marks_obtained"));
        m.setTotalMarks(rs.getDouble("total_marks"));
        m.setExamDate(rs.getString("exam_date"));
        try { m.setStudentName(rs.getString("student_name")); } catch (SQLException ex) {}
        try { m.setSubjectName(rs.getString("subject_name")); } catch (SQLException ex) {}
        try { m.setStudentIdCode(rs.getString("student_code")); } catch (SQLException ex) {}
        return m;
    }

    private String getCurrentDate() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
    }
}
