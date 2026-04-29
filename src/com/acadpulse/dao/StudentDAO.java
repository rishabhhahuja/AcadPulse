package com.acadpulse.dao;

import com.acadpulse.db.DBConnection;
import com.acadpulse.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentDAO.java - Database operations for Students table.
 * FIX: All statements now use try-with-resources.
 */
public class StudentDAO {

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentId(rs.getString("student_id"));
        s.setName(rs.getString("name"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setClassName(rs.getString("class_name"));
        s.setSection(rs.getString("section"));
        s.setEnrollmentDate(rs.getString("enrollment_date"));
        s.setGender(rs.getString("gender"));
        s.setAddress(rs.getString("address"));
        return s;
    }

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students " +
                     "(student_id, name, email, phone, class_name, section, gender, address) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getPhone());
            ps.setString(5, student.getClassName());
            ps.setString(6, student.getSection());
            ps.setString(7, student.getGender());
            ps.setString(8, student.getAddress());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[StudentDAO] AddStudent error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET " +
                     "name=?, email=?, phone=?, class_name=?, section=?, gender=?, address=? " +
                     "WHERE id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getClassName());
            ps.setString(5, student.getSection());
            ps.setString(6, student.getGender());
            ps.setString(7, student.getAddress());
            ps.setInt(8, student.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[StudentDAO] UpdateStudent error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteStudent(int id) {
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[StudentDAO] DeleteStudent error: " + e.getMessage());
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM students ORDER BY class_name, name")) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[StudentDAO] GetAllStudents error: " + e.getMessage());
        }
        return list;
    }

    public List<Student> getStudentsByClass(String className) {
        List<Student> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("SELECT * FROM students WHERE class_name = ? ORDER BY name")) {
            ps.setString(1, className);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[StudentDAO] GetStudentsByClass error: " + e.getMessage());
        }
        return list;
    }

    public List<Student> searchStudents(String keyword) {
        List<Student> list = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStudents();
        }
        String sql = "SELECT * FROM students WHERE " +
                     "name LIKE ? OR student_id LIKE ? OR email LIKE ? OR phone LIKE ? " +
                     "ORDER BY name";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword.trim() + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ps.setString(4, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[StudentDAO] SearchStudents error: " + e.getMessage());
        }
        return list;
    }

    public Student getStudentById(int id) {
        try (PreparedStatement ps = DBConnection.getConnection()
                .prepareStatement("SELECT * FROM students WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("[StudentDAO] GetStudentById error: " + e.getMessage());
        }
        return null;
    }

    public String generateNextStudentId() {
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT student_id FROM students ORDER BY id DESC LIMIT 1")) {
            if (rs.next()) {
                String lastId = rs.getString("student_id");
                String numPart = lastId.replaceAll("[^0-9]", "");
                int num = Integer.parseInt(numPart) + 1;
                return String.format("STU%03d", num);
            }
        } catch (Exception e) {
            System.err.println("[StudentDAO] GenerateNextStudentId error: " + e.getMessage());
        }
        return "STU001";
    }

    public List<String> getDistinctClasses() {
        List<String> classes = new ArrayList<>();
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT class_name FROM students ORDER BY class_name")) {
            while (rs.next()) {
                classes.add(rs.getString("class_name"));
            }
        } catch (SQLException e) {
            System.err.println("[StudentDAO] GetDistinctClasses error: " + e.getMessage());
        }
        return classes;
    }

    public int getTotalStudentCount() {
        try (Statement stmt = DBConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM students")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[StudentDAO] Count error: " + e.getMessage());
        }
        return 0;
    }
}
