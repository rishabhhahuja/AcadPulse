package com.acadpulse.db;

import java.sql.*;

/**
 * DatabaseInitializer.java - Schema Setup & Seed Data
 * v2.0: Added STUDENT role, student_db_id in users, sample student accounts.
 */
public class DatabaseInitializer {

    public static void initialize() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement  stmt = conn.createStatement();

            // ─── TABLE: users ─────────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  username      TEXT NOT NULL UNIQUE," +
                "  password      TEXT NOT NULL," +
                "  role          TEXT NOT NULL DEFAULT 'TEACHER'," +
                "  full_name     TEXT," +
                "  student_db_id INTEGER DEFAULT 0," +
                "  created_at    TEXT DEFAULT (datetime('now'))" +
                ")"
            );

            // Add student_db_id to existing databases that don't have it yet
            try { stmt.execute("ALTER TABLE users ADD COLUMN student_db_id INTEGER DEFAULT 0"); }
            catch (SQLException ignored) { /* column already exists */ }

            // ─── TABLE: students ──────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS students (" +
                "  id               INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  student_id       TEXT NOT NULL UNIQUE," +
                "  name             TEXT NOT NULL," +
                "  email            TEXT," +
                "  phone            TEXT," +
                "  class_name       TEXT NOT NULL," +
                "  section          TEXT NOT NULL DEFAULT 'A'," +
                "  enrollment_date  TEXT DEFAULT (date('now'))," +
                "  gender           TEXT DEFAULT 'Other'," +
                "  address          TEXT" +
                ")"
            );

            // ─── TABLE: subjects ──────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS subjects (" +
                "  id            INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  subject_name  TEXT NOT NULL," +
                "  subject_code  TEXT NOT NULL UNIQUE," +
                "  class_name    TEXT NOT NULL" +
                ")"
            );

            // ─── TABLE: attendance ────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS attendance (" +
                "  id          INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  student_id  INTEGER NOT NULL," +
                "  subject_id  INTEGER NOT NULL," +
                "  date        TEXT NOT NULL," +
                "  status      TEXT NOT NULL DEFAULT 'PRESENT'," +
                "  marked_by   INTEGER," +
                "  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE," +
                "  FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE," +
                "  UNIQUE(student_id, subject_id, date)" +
                ")"
            );

            // ─── TABLE: marks ─────────────────────────────────────────────────
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS marks (" +
                "  id              INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  student_id      INTEGER NOT NULL," +
                "  subject_id      INTEGER NOT NULL," +
                "  exam_type       TEXT NOT NULL," +
                "  marks_obtained  REAL NOT NULL," +
                "  total_marks     REAL NOT NULL DEFAULT 100," +
                "  exam_date       TEXT DEFAULT (date('now'))," +
                "  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE," +
                "  FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE" +
                ")"
            );

            // ─── SEED: System users ───────────────────────────────────────────
            String insertUser = "INSERT OR IGNORE INTO users (username, password, role, full_name, student_db_id) VALUES (?, ?, ?, ?, 0)";
            seedUser(conn, insertUser, "admin",   "admin123",   "ADMIN",   "System Administrator");
            seedUser(conn, insertUser, "teacher", "teacher123", "TEACHER", "Ms. Priya Sharma");
            seedUser(conn, insertUser, "teacher2","teacher123", "TEACHER", "Mr. Rahul Gupta");

            // ─── SEED: Subjects ───────────────────────────────────────────────
            String[][] subjects = {
                {"Mathematics",      "MATH101", "Class 10"},
                {"Physics",          "PHY101",  "Class 10"},
                {"Chemistry",        "CHEM101", "Class 10"},
                {"Biology",          "BIO101",  "Class 10"},
                {"English",          "ENG101",  "Class 10"},
                {"Computer Science", "CS101",   "Class 10"},
                {"Mathematics",      "MATH201", "Class 11"},
                {"Physics",          "PHY201",  "Class 11"},
                {"Chemistry",        "CHEM201", "Class 11"},
                {"English",          "ENG201",  "Class 11"},
                {"Computer Science", "CS201",   "Class 11"},
                {"Economics",        "ECO201",  "Class 11"},
            };
            String insertSubject = "INSERT OR IGNORE INTO subjects (subject_name, subject_code, class_name) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSubject)) {
                for (String[] s : subjects) {
                    ps.setString(1, s[0]); ps.setString(2, s[1]); ps.setString(3, s[2]);
                    ps.executeUpdate();
                }
            }

            // ─── SEED: Sample students ────────────────────────────────────────
            String[][] sampleStudents = {
                {"STU2024001", "Aarav Mehta",     "aarav@school.edu",   "9876543210", "Class 10", "A", "Male"},
                {"STU2024002", "Priya Sharma",    "priya@school.edu",   "9876543211", "Class 10", "A", "Female"},
                {"STU2024003", "Rohan Verma",     "rohan@school.edu",   "9876543212", "Class 10", "B", "Male"},
                {"STU2024004", "Ananya Singh",    "ananya@school.edu",  "9876543213", "Class 11", "A", "Female"},
                {"STU2024005", "Karan Patel",     "karan@school.edu",   "9876543214", "Class 11", "A", "Male"},
                {"STU2024006", "Divya Nair",      "divya@school.edu",   "9876543215", "Class 11", "B", "Female"},
            };
            String insertStudent =
                "INSERT OR IGNORE INTO students (student_id, name, email, phone, class_name, section, gender) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertStudent)) {
                for (String[] s : sampleStudents) {
                    ps.setString(1, s[0]); ps.setString(2, s[1]); ps.setString(3, s[2]);
                    ps.setString(4, s[3]); ps.setString(5, s[4]); ps.setString(6, s[5]);
                    ps.setString(7, s[6]);
                    ps.executeUpdate();
                }
            }

            // ─── SEED: Student user accounts (linked to students) ────────────
            // Credentials: username = lowercase student_id, password = "student123"
            String[][] studentUsers = {
                {"stu2024001", "student123", "STU2024001"},
                {"stu2024002", "student123", "STU2024002"},
                {"stu2024003", "student123", "STU2024003"},
                {"stu2024004", "student123", "STU2024004"},
                {"stu2024005", "student123", "STU2024005"},
                {"stu2024006", "student123", "STU2024006"},
            };
            String insertStudentUser =
                "INSERT OR IGNORE INTO users (username, password, role, full_name, student_db_id) " +
                "VALUES (?, ?, 'STUDENT', (" +
                "  SELECT name FROM students WHERE student_id = ?" +
                "), (" +
                "  SELECT id FROM students WHERE student_id = ?" +
                "))";
            try (PreparedStatement ps = conn.prepareStatement(insertStudentUser)) {
                for (String[] su : studentUsers) {
                    ps.setString(1, su[0]);
                    ps.setString(2, hashPassword(su[1]));
                    ps.setString(3, su[2]);
                    ps.setString(4, su[2]);
                    ps.executeUpdate();
                }
            }

            // ─── SEED: Sample marks for demo ──────────────────────────────────
            seedSampleMarks(conn);

            // ─── SEED: Sample attendance for demo ────────────────────────────
            seedSampleAttendance(conn);

            stmt.close();
            System.out.println("[DB] v2.0 schema initialized successfully.");

        } catch (SQLException e) {
            System.err.println("[DB] CRITICAL: Initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedUser(Connection conn, String sql, String username,
                                  String password, String role, String fullName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ps.setString(3, role);
            ps.setString(4, fullName);
            ps.executeUpdate();
        }
    }

    private static void seedSampleMarks(Connection conn) throws SQLException {
        // Only seed if no marks exist yet
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM marks")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        // Get subject IDs for Class 10
        int[] subIds = getSubjectIds(conn, "Class 10", new String[]{"MATH101","PHY101","CHEM101","ENG101","CS101"});
        // Get student IDs
        int[] stuIds = getStudentIds(conn, new String[]{"STU2024001","STU2024002","STU2024003"});
        if (subIds.length == 0 || stuIds.length == 0) return;

        String[][] examData = {
            // {studentIndex, subjectIndex, examType, obtained, total}
            {"0","0","Mid-Term","78","100"}, {"0","1","Mid-Term","82","100"}, {"0","2","Mid-Term","70","100"},
            {"0","3","Mid-Term","88","100"}, {"0","4","Mid-Term","91","100"},
            {"0","0","Final","85","100"},    {"0","1","Final","79","100"},    {"0","2","Final","74","100"},
            {"0","3","Final","90","100"},    {"0","4","Final","94","100"},
            {"1","0","Mid-Term","65","100"}, {"1","1","Mid-Term","71","100"}, {"1","2","Mid-Term","68","100"},
            {"1","3","Mid-Term","80","100"}, {"1","4","Mid-Term","75","100"},
            {"1","0","Final","70","100"},    {"1","1","Final","68","100"},    {"1","2","Final","72","100"},
            {"1","3","Final","82","100"},    {"1","4","Final","78","100"},
            {"2","0","Mid-Term","55","100"}, {"2","1","Mid-Term","62","100"}, {"2","2","Mid-Term","48","100"},
            {"2","3","Mid-Term","72","100"}, {"2","4","Mid-Term","80","100"},
            {"2","0","Final","60","100"},    {"2","1","Final","58","100"},    {"2","2","Final","52","100"},
            {"2","3","Final","75","100"},    {"2","4","Final","83","100"},
        };

        String sql = "INSERT OR IGNORE INTO marks (student_id, subject_id, exam_type, marks_obtained, total_marks, exam_date) VALUES (?, ?, ?, ?, ?, date('now','-30 days'))";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] row : examData) {
                int si = Integer.parseInt(row[0]);
                int sj = Integer.parseInt(row[1]);
                if (si >= stuIds.length || sj >= subIds.length) continue;
                ps.setInt(1, stuIds[si]); ps.setInt(2, subIds[sj]);
                ps.setString(3, row[2]);
                ps.setDouble(4, Double.parseDouble(row[3]));
                ps.setDouble(5, Double.parseDouble(row[4]));
                ps.executeUpdate();
            }
        }
    }

    private static void seedSampleAttendance(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM attendance")) {
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        int[] subIds = getSubjectIds(conn, "Class 10", new String[]{"MATH101","PHY101","CHEM101","ENG101","CS101"});
        int[] stuIds = getStudentIds(conn, new String[]{"STU2024001","STU2024002","STU2024003"});
        if (subIds.length == 0 || stuIds.length == 0) return;

        // Attendance statuses: P=Present, A=Absent
        // Student 0: 90% overall, Student 1: 78%, Student 2: 65%
        String[][] patterns = {
            {"P","P","P","P","P","P","P","P","P","A"}, // stu0 - 90%
            {"P","P","P","P","P","P","P","A","P","A"}, // stu1 - 80%
            {"P","P","A","P","A","P","P","A","A","P"}, // stu2 - 60%
        };

        String sql = "INSERT OR IGNORE INTO attendance (student_id, subject_id, date, status) VALUES (?, ?, date('now',? || ' days'), ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int s = 0; s < stuIds.length && s < patterns.length; s++) {
                for (int sub = 0; sub < subIds.length; sub++) {
                    for (int d = 0; d < patterns[s].length; d++) {
                        ps.setInt(1, stuIds[s]);
                        ps.setInt(2, subIds[sub]);
                        ps.setString(3, "-" + (patterns[s].length - d));
                        ps.setString(4, patterns[s][d].equals("P") ? "PRESENT" : "ABSENT");
                        ps.executeUpdate();
                    }
                }
            }
        }
    }

    private static int[] getSubjectIds(Connection conn, String className, String[] codes) throws SQLException {
        int[] ids = new int[codes.length];
        String sql = "SELECT id FROM subjects WHERE subject_code = ? AND class_name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < codes.length; i++) {
                ps.setString(1, codes[i]); ps.setString(2, className);
                try (ResultSet rs = ps.executeQuery()) {
                    ids[i] = rs.next() ? rs.getInt(1) : -1;
                }
            }
        }
        // Filter out -1s
        int count = 0;
        for (int id : ids) if (id > 0) count++;
        int[] result = new int[count];
        int ri = 0;
        for (int id : ids) if (id > 0) result[ri++] = id;
        return result;
    }

    private static int[] getStudentIds(Connection conn, String[] studentIds) throws SQLException {
        int[] ids = new int[studentIds.length];
        String sql = "SELECT id FROM students WHERE student_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < studentIds.length; i++) {
                ps.setString(1, studentIds[i]);
                try (ResultSet rs = ps.executeQuery()) {
                    ids[i] = rs.next() ? rs.getInt(1) : -1;
                }
            }
        }
        int count = 0;
        for (int id : ids) if (id > 0) count++;
        int[] result = new int[count];
        int ri = 0;
        for (int id : ids) if (id > 0) result[ri++] = id;
        return result;
    }

    public static String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
