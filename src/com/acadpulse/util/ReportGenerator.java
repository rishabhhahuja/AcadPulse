package com.acadpulse.util;

import com.acadpulse.model.Marks;
import com.acadpulse.model.Student;
import com.acadpulse.service.AnalyticsService;
import com.acadpulse.service.AttendanceService;
import com.acadpulse.service.MarksService;
import com.acadpulse.service.StudentService;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * ReportGenerator.java — Generates HTML performance reports.
 *
 * Outputs a self-contained .html file with inline CSS.
 * Opens cleanly in any browser — no external dependencies.
 *
 * Report types:
 *  1. Individual student report  (marks, attendance, grade, alerts)
 *  2. Class report               (all students in one class)
 *  3. Full school report         (all classes, className = null)
 */
public class ReportGenerator {

    private static final StudentService    studentService   = new StudentService();
    private static final MarksService      marksService     = new MarksService();
    private static final AttendanceService attService       = new AttendanceService();
    private static final AnalyticsService  analyticsService = new AnalyticsService();

    // ─── PUBLIC API ──────────────────────────────────────────────────────────

    /** Generates a full HTML performance report for one student. */
    public static String generateStudentReport(int studentId, String outputDir) {
        Student student = studentService.getStudentById(studentId);
        if (student == null) return null;

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String filename  = outputDir + File.separator +
                           "Report_" + student.getStudentId() + "_" + timestamp + ".html";

        List<Marks>          marksList = marksService.getMarksByStudent(studentId);
        Map<String, Double>  subAvg    = marksService.getSubjectAverageForStudent(studentId);
        Map<String, Double>  attMap    = analyticsService.getAttendanceMapWithNames(studentId);
        double overallMarks = analyticsService.getOverallPerformance(studentId);
        double overallAtt   = analyticsService.getOverallAttendance(studentId);
        String overallGrade = analyticsService.getOverallGrade(studentId);
        List<String> alerts = analyticsService.generateAlerts(studentId);

        StringBuilder html = new StringBuilder();
        html.append(htmlHead("Student Report — " + student.getName()));
        html.append(pageHeader("Student Performance Report",
            "Generated on " + new SimpleDateFormat("dd MMMM yyyy, hh:mm a").format(new Date())));

        // Summary cards
        html.append("<div class='cards'>");
        html.append(statCard("Overall Average", String.format("%.1f%%", overallMarks), gradeColor(overallMarks)));
        html.append(statCard("Attendance", String.format("%.1f%%", overallAtt), overallAtt >= 75 ? "#10b981" : "#ef4444"));
        html.append(statCard("Final Grade", overallGrade.isEmpty() ? "—" : overallGrade, gradeLetterColor(overallGrade)));
        html.append(statCard("Exams Recorded", String.valueOf(marksList.size()), "#6366f1"));
        html.append("</div>");

        // Student info
        html.append(sectionTitle("Student Information"));
        html.append("<table class='info-table'>");
        html.append(infoRow("Student ID", student.getStudentId()));
        html.append(infoRow("Full Name",   student.getName()));
        html.append(infoRow("Class",       student.getClassName() + " — Section " + student.getSection()));
        html.append(infoRow("Gender",      nvl(student.getGender())));
        html.append(infoRow("Email",       nvl(student.getEmail())));
        html.append(infoRow("Phone",       nvl(student.getPhone())));
        html.append(infoRow("Enrolled On", nvl(student.getEnrollmentDate())));
        html.append("</table>");

        // Marks table
        html.append(sectionTitle("Academic Performance — Exam-wise Marks"));
        if (marksList.isEmpty()) {
            html.append("<p class='empty'>No marks recorded for this student.</p>");
        } else {
            html.append("<table class='data-table'>");
            html.append("<thead><tr><th>Subject</th><th>Exam Type</th><th>Obtained</th><th>Total</th><th>Percent</th><th>Grade</th></tr></thead>");
            html.append("<tbody>");
            for (Marks m : marksList) {
                String gc = gradeColor(m.getPercentage());
                html.append("<tr>")
                    .append(td(m.getSubjectName())).append(td(m.getExamType()))
                    .append(td(String.format("%.0f", m.getMarksObtained())))
                    .append(td(String.format("%.0f", m.getTotalMarks())))
                    .append(td(String.format("%.1f%%", m.getPercentage())))
                    .append("<td><span class='grade-badge' style='background:" + gc + "20;color:" + gc + "'>" + m.getGrade() + "</span></td>")
                    .append("</tr>");
            }
            html.append("</tbody></table>");
        }

        // Subject averages with progress bars
        if (!subAvg.isEmpty()) {
            html.append(sectionTitle("Subject-wise Average Performance"));
            html.append("<table class='data-table'>");
            html.append("<thead><tr><th>Subject</th><th>Average</th><th>Grade</th><th>Progress</th></tr></thead>");
            html.append("<tbody>");
            for (Map.Entry<String, Double> e : subAvg.entrySet()) {
                double avg = e.getValue();
                String gc  = gradeColor(avg);
                html.append("<tr>")
                    .append(td(e.getKey()))
                    .append(td(String.format("%.1f%%", avg)))
                    .append("<td><span class='grade-badge' style='background:" + gc + "20;color:" + gc + "'>" + gradeFromPct(avg) + "</span></td>")
                    .append("<td>").append(progressBar(avg, gc)).append("</td>")
                    .append("</tr>");
            }
            html.append("</tbody></table>");
        }

        // Attendance summary
        html.append(sectionTitle("Attendance Summary"));
        if (attMap.isEmpty()) {
            html.append("<p class='empty'>No attendance records found.</p>");
        } else {
            html.append("<table class='data-table'>");
            html.append("<thead><tr><th>Subject</th><th>Attendance %</th><th>Status</th><th>Progress</th></tr></thead>");
            html.append("<tbody>");
            for (Map.Entry<String, Double> e : attMap.entrySet()) {
                double pct = e.getValue();
                boolean ok = pct >= 75;
                String color = ok ? "#10b981" : "#ef4444";
                html.append("<tr>")
                    .append(td(e.getKey()))
                    .append(td(String.format("%.1f%%", pct)))
                    .append("<td><span class='status-badge " + (ok ? "ok" : "warn") + "'>" + (ok ? "Good" : "Low ⚠") + "</span></td>")
                    .append("<td>").append(progressBar(pct, color)).append("</td>")
                    .append("</tr>");
            }
            html.append("</tbody></table>");
        }

        // Alerts
        if (!alerts.isEmpty()) {
            html.append(sectionTitle("Analytics Alerts"));
            html.append("<ul class='alerts'>");
            for (String a : alerts) {
                html.append("<li>").append(escHtml(a)).append("</li>");
            }
            html.append("</ul>");
        }

        html.append(htmlFooter());
        return writeFile(filename, outputDir, html.toString());
    }

    /** Generates a class-wide summary report (or full-school if className is null). */
    public static String generateClassReport(String className, String outputDir) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String safeClass = (className == null ? "FullSchool" : className.replace(" ", "_"));
        String filename  = outputDir + File.separator + "ClassReport_" + safeClass + "_" + timestamp + ".html";

        List<Student> students = (className == null)
            ? studentService.getAllStudents()
            : studentService.getStudentsByClass(className);

        String reportTitle = (className == null) ? "Full School Performance Report" :
                             "Class Report — " + className;

        StringBuilder html = new StringBuilder();
        html.append(htmlHead(reportTitle));
        html.append(pageHeader(reportTitle,
            "Generated on " + new SimpleDateFormat("dd MMMM yyyy, hh:mm a").format(new Date())));

        html.append("<div class='cards'>");
        html.append(statCard("Total Students", String.valueOf(students.size()), "#3b82f6"));
        if (className != null) html.append(statCard("Class", className, "#6366f1"));
        html.append("</div>");

        if (students.isEmpty()) {
            html.append("<p class='empty'>No students found.</p>");
        } else {
            html.append(sectionTitle("Student Performance Summary"));
            html.append("<table class='data-table'>");
            html.append("<thead><tr><th>#</th><th>Student ID</th><th>Name</th><th>Class</th><th>Avg Marks</th><th>Attendance</th><th>Grade</th></tr></thead>");
            html.append("<tbody>");
            int rank = 1;
            for (Student s : students) {
                double marks = analyticsService.getOverallPerformance(s.getId());
                double att   = analyticsService.getOverallAttendance(s.getId());
                String grade = analyticsService.getOverallGrade(s.getId());
                String gc    = gradeColor(marks);
                String ac    = att >= 75 ? "#10b981" : "#ef4444";
                html.append("<tr>")
                    .append(td(String.valueOf(rank++)))
                    .append(td(s.getStudentId()))
                    .append(td("<strong>" + escHtml(s.getName()) + "</strong>"))
                    .append(td(s.getClassName() + " " + s.getSection()))
                    .append("<td style='color:" + gc + ";font-weight:600'>" + String.format("%.1f%%", marks) + "</td>")
                    .append("<td style='color:" + ac + ";font-weight:600'>" + String.format("%.1f%%", att) + "</td>")
                    .append("<td><span class='grade-badge' style='background:" + gc + "20;color:" + gc + "'>" + (grade.isEmpty() ? "—" : grade) + "</span></td>")
                    .append("</tr>");
            }
            html.append("</tbody></table>");
        }

        html.append(htmlFooter());
        return writeFile(filename, outputDir, html.toString());
    }

    // ─── HTML BUILDING BLOCKS ────────────────────────────────────────────────

    private static String htmlHead(String title) {
        return "<!DOCTYPE html>\n<html lang='en'>\n<head>\n" +
            "<meta charset='UTF-8'>\n" +
            "<meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
            "<title>" + escHtml(title) + "</title>\n" +
            "<style>\n" + getCss() + "\n</style>\n</head>\n<body>\n";
    }

    private static String pageHeader(String title, String subtitle) {
        return "<div class='page-header'>" +
            "<div class='logo'>AcadPulse</div>" +
            "<h1>" + escHtml(title) + "</h1>" +
            "<p class='subtitle'>" + escHtml(subtitle) + "</p>" +
            "</div>\n";
    }

    private static String sectionTitle(String title) {
        return "<h2 class='section-title'>" + escHtml(title) + "</h2>\n";
    }

    private static String statCard(String label, String value, String color) {
        return "<div class='card'>" +
            "<div class='card-value' style='color:" + color + "'>" + escHtml(value) + "</div>" +
            "<div class='card-label'>" + escHtml(label) + "</div>" +
            "</div>";
    }

    private static String infoRow(String key, String value) {
        return "<tr><td class='info-key'>" + escHtml(key) + "</td>" +
               "<td class='info-val'>" + escHtml(value) + "</td></tr>\n";
    }

    private static String td(String content) {
        return "<td>" + content + "</td>";
    }

    private static String progressBar(double pct, String color) {
        int w = (int) Math.max(0, Math.min(100, pct));
        return "<div class='progress-wrap'><div class='progress-bar' style='width:" + w +
               "%;background:" + color + "'></div></div>";
    }

    private static String htmlFooter() {
        return "<div class='footer'>" +
            "<p>This report was auto-generated by <strong>AcadPulse</strong> — Intelligent Student Analytics System.</p>" +
            "<p>Generated on " + new SimpleDateFormat("dd MMMM yyyy 'at' hh:mm a").format(new Date()) + "</p>" +
            "</div>\n</body>\n</html>";
    }

    // ─── CSS ─────────────────────────────────────────────────────────────────

    private static String getCss() {
        return "* { box-sizing: border-box; margin: 0; padding: 0; }\n" +
            "body { font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;\n" +
            "       background: #f8fafc; color: #0f172a; font-size: 14px; }\n" +
            ".page-header { background: #0f172a; color: white; padding: 36px 48px 30px;\n" +
            "               border-bottom: 4px solid #2563eb; }\n" +
            ".page-header .logo { font-size: 13px; font-weight: 700; color: #3b82f6;\n" +
            "                     letter-spacing: 2px; text-transform: uppercase; margin-bottom: 10px; }\n" +
            ".page-header h1 { font-size: 24px; font-weight: 700; color: white; }\n" +
            ".page-header .subtitle { color: #94a3b8; margin-top: 6px; font-size: 13px; }\n" +
            ".cards { display: flex; gap: 16px; padding: 28px 48px 0; flex-wrap: wrap; }\n" +
            ".card { background: white; border: 1px solid #e2e8f0; border-radius: 8px;\n" +
            "         padding: 20px 24px; min-width: 160px; flex: 1; }\n" +
            ".card-value { font-size: 28px; font-weight: 700; }\n" +
            ".card-label { font-size: 12px; color: #64748b; margin-top: 4px; font-weight: 600;\n" +
            "              text-transform: uppercase; letter-spacing: 0.5px; }\n" +
            ".section-title { font-size: 15px; font-weight: 700; color: #1e293b;\n" +
            "                  margin: 32px 48px 12px; padding-bottom: 8px;\n" +
            "                  border-bottom: 2px solid #e2e8f0; }\n" +
            ".info-table { width: calc(100% - 96px); margin: 0 48px; border-collapse: collapse;\n" +
            "              background: white; border: 1px solid #e2e8f0; border-radius: 8px;\n" +
            "              overflow: hidden; }\n" +
            ".info-key { width: 200px; padding: 11px 18px; background: #f8fafc;\n" +
            "             font-weight: 600; color: #64748b; font-size: 13px; }\n" +
            ".info-val { padding: 11px 18px; color: #0f172a; }\n" +
            ".info-table tr { border-bottom: 1px solid #f1f5f9; }\n" +
            ".data-table { width: calc(100% - 96px); margin: 0 48px; border-collapse: collapse;\n" +
            "              background: white; border: 1px solid #e2e8f0; border-radius: 8px;\n" +
            "              overflow: hidden; }\n" +
            ".data-table thead tr { background: #f8fafc; }\n" +
            ".data-table th { padding: 11px 16px; text-align: left; font-size: 11px;\n" +
            "                  font-weight: 700; color: #64748b; text-transform: uppercase;\n" +
            "                  letter-spacing: 0.5px; border-bottom: 1px solid #e2e8f0; }\n" +
            ".data-table td { padding: 11px 16px; border-bottom: 1px solid #f1f5f9;\n" +
            "                  color: #334155; }\n" +
            ".data-table tbody tr:last-child td { border-bottom: none; }\n" +
            ".data-table tbody tr:hover td { background: #f8fafc; }\n" +
            ".grade-badge { display: inline-block; padding: 2px 10px; border-radius: 999px;\n" +
            "               font-size: 12px; font-weight: 700; }\n" +
            ".status-badge { display: inline-block; padding: 3px 10px; border-radius: 999px;\n" +
            "                font-size: 11px; font-weight: 700; }\n" +
            ".status-badge.ok   { background: #d1fae5; color: #065f46; }\n" +
            ".status-badge.warn { background: #fee2e2; color: #991b1b; }\n" +
            ".progress-wrap { width: 120px; height: 6px; background: #e2e8f0;\n" +
            "                  border-radius: 999px; overflow: hidden; }\n" +
            ".progress-bar  { height: 100%; border-radius: 999px; transition: width 0.3s; }\n" +
            ".alerts { margin: 0 48px; padding: 0; list-style: none; }\n" +
            ".alerts li { background: #fff7ed; border-left: 3px solid #f59e0b;\n" +
            "              padding: 10px 16px; margin-bottom: 8px; border-radius: 0 6px 6px 0;\n" +
            "              color: #92400e; font-size: 13px; }\n" +
            ".empty { margin: 12px 48px; color: #94a3b8; font-style: italic; }\n" +
            ".footer { margin: 40px 48px 32px; padding-top: 20px;\n" +
            "           border-top: 1px solid #e2e8f0; color: #94a3b8; font-size: 12px; }\n" +
            ".footer p { margin-bottom: 4px; }\n";
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private static String gradeFromPct(double pct) {
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B+";
        if (pct >= 60) return "B";
        if (pct >= 50) return "C";
        if (pct >= 40) return "D";
        return "F";
    }

    private static String gradeColor(double pct) {
        if (pct >= 80) return "#10b981"; // emerald
        if (pct >= 60) return "#3b82f6"; // blue
        if (pct >= 40) return "#f59e0b"; // amber
        return "#ef4444";                // red
    }

    private static String gradeLetterColor(String grade) {
        if (grade == null) return "#94a3b8";
        return switch (grade) {
            case "A+", "A" -> "#10b981";
            case "B+", "B" -> "#3b82f6";
            case "C"       -> "#f59e0b";
            default        -> "#ef4444";
        };
    }

    private static String nvl(String s) {
        return (s == null || s.trim().isEmpty()) ? "N/A" : s.trim();
    }

    private static String escHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }

    private static String writeFile(String filename, String outputDir, String content) {
        try {
            File dir = new File(outputDir);
            if (!dir.exists()) dir.mkdirs();
            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(filename), java.nio.charset.StandardCharsets.UTF_8))) {
                writer.print(content);
            }
            System.out.println("[Report] Saved: " + filename);
            return filename;
        } catch (IOException e) {
            System.err.println("[Report] Failed to write: " + e.getMessage());
            return null;
        }
    }
}
