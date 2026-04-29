package com.acadpulse.dao;

import com.acadpulse.db.DBConnection;
import com.acadpulse.model.Subject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SubjectDAO.java - Database operations for Subjects table.
 * FIX: All statements now use try-with-resources.
 */
public class SubjectDAO {

    public List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM subjects ORDER BY class_name, subject_name")) {
            while (rs.next()) {
                list.add(new Subject(
                    rs.getInt("id"),
                    rs.getString("subject_name"),
                    rs.getString("subject_code"),
                    rs.getString("class_name")
                ));
            }
        } catch (SQLException e) {
            System.err.println("[SubjectDAO] GetAllSubjects error: " + e.getMessage());
        }
        return list;
    }

    public List<Subject> getSubjectsByClass(String className) {
        List<Subject> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("SELECT * FROM subjects WHERE class_name = ? ORDER BY subject_name")) {
            ps.setString(1, className);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Subject(
                        rs.getInt("id"),
                        rs.getString("subject_name"),
                        rs.getString("subject_code"),
                        rs.getString("class_name")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("[SubjectDAO] GetSubjectsByClass error: " + e.getMessage());
        }
        return list;
    }

    public boolean addSubject(Subject subject) {
        String sql = "INSERT INTO subjects (subject_name, subject_code, class_name) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, subject.getSubjectName());
            ps.setString(2, subject.getSubjectCode());
            ps.setString(3, subject.getClassName());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[SubjectDAO] AddSubject error: " + e.getMessage());
            return false;
        }
    }

    public List<String> getDistinctClasses() {
        List<String> classes = new ArrayList<>();
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT class_name FROM subjects ORDER BY class_name")) {
            while (rs.next()) classes.add(rs.getString("class_name"));
        } catch (SQLException e) {
            System.err.println("[SubjectDAO] GetDistinctClasses error: " + e.getMessage());
        }
        return classes;
    }

    public Subject getSubjectById(int id) {
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("SELECT * FROM subjects WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Subject(
                        rs.getInt("id"),
                        rs.getString("subject_name"),
                        rs.getString("subject_code"),
                        rs.getString("class_name")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[SubjectDAO] GetSubjectById error: " + e.getMessage());
        }
        return null;
    }
}
