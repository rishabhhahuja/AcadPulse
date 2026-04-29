package com.acadpulse.ui;

import com.acadpulse.model.Marks;
import com.acadpulse.model.User;
import com.acadpulse.service.AnalyticsService;
import com.acadpulse.service.MarksService;
import com.acadpulse.util.ReportGenerator;
import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * StudentPortalPanel.java - Personal self-service portal for STUDENT role.
 *
 * Shows only the logged-in student's own data:
 *  - Summary cards (attendance %, average grade, overall mark)
 *  - Subject-wise attendance table
 *  - Exam marks table
 *  - One-click personal report generation
 */
public class StudentPortalPanel extends JPanel {

    private final User             student;
    private final AnalyticsService analyticsService = new AnalyticsService();
    private final MarksService     marksService     = new MarksService();

    // Summary stat labels (refreshed on load)
    private JLabel avgMarksVal, attendanceVal, gradeVal;

    // Tables
    private DefaultTableModel marksTableModel;
    private DefaultTableModel attTableModel;

    private JLabel statusLabel;
    private static final String REPORTS_DIR = "reports";

    public StudentPortalPanel(User student) {
        this.student = student;
        setLayout(new BorderLayout());
        setBackground(UITheme.PRIMARY_BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // ─── Greeting ──────────────────────────────────────────────────────
        JPanel greeting = new JPanel(new BorderLayout());
        greeting.setOpaque(false);

        String hour = new SimpleDateFormat("HH").format(new Date());
        int h = Integer.parseInt(hour);
        String time = h < 12 ? "Good Morning" : h < 17 ? "Good Afternoon" : "Good Evening";

        JLabel greetLbl = new JLabel(time + ", " + student.getFullName());
        greetLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        greetLbl.setForeground(UITheme.TEXT_PRIMARY);

        JLabel dateLbl = new JLabel(new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date()));
        dateLbl.setFont(UITheme.FONT_BODY);
        dateLbl.setForeground(UITheme.TEXT_SECONDARY);

        JPanel greetLeft = new JPanel();
        greetLeft.setLayout(new BoxLayout(greetLeft, BoxLayout.Y_AXIS));
        greetLeft.setOpaque(false);
        greetLeft.add(greetLbl);
        greetLeft.add(Box.createVerticalStrut(2));
        greetLeft.add(dateLbl);
        greeting.add(greetLeft, BorderLayout.WEST);

        // Quick report button (top-right)
        JButton quickReportBtn = UITheme.primaryButton("Download My Report");
        quickReportBtn.setBackground(UITheme.STUDENT_COLOR);
        quickReportBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { quickReportBtn.setBackground(UITheme.STUDENT_DARK); }
            public void mouseExited(java.awt.event.MouseEvent e)  { quickReportBtn.setBackground(UITheme.STUDENT_COLOR); }
        });
        quickReportBtn.addActionListener(e -> generateReport());
        JPanel reportBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        reportBtnPanel.setOpaque(false);
        reportBtnPanel.add(quickReportBtn);
        greeting.add(reportBtnPanel, BorderLayout.EAST);

        content.add(greeting);
        content.add(Box.createVerticalStrut(22));

        // ─── Summary Cards ─────────────────────────────────────────────────
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        avgMarksVal  = new JLabel("—");
        attendanceVal = new JLabel("—");
        gradeVal     = new JLabel("—");

        statsRow.add(buildStatCard("Overall Average",  avgMarksVal,  "%", UITheme.ACCENT));
        statsRow.add(buildStatCard("Attendance",       attendanceVal,"%", UITheme.STUDENT_COLOR));
        statsRow.add(buildStatCard("Overall Grade",    gradeVal,     "",  UITheme.WARNING));

        content.add(statsRow);
        content.add(Box.createVerticalStrut(24));

        // ─── Main data area: Attendance + Marks side by side ───────────────
        JPanel dataRow = new JPanel(new GridLayout(1, 2, 16, 0));
        dataRow.setOpaque(false);
        dataRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        dataRow.add(buildAttendanceCard());
        dataRow.add(buildMarksCard());

        content.add(dataRow);
        content.add(Box.createVerticalStrut(14));

        // ─── Status bar ────────────────────────────────────────────────────
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);
        content.add(statusLabel);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    // ─── STAT CARD ────────────────────────────────────────────────────────────

    private JPanel buildStatCard(String label, JLabel valueLabel, String suffix, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(18, 20, 18, 20)
        ));

        JPanel textArea = new JPanel();
        textArea.setLayout(new BoxLayout(textArea, BoxLayout.Y_AXIS));
        textArea.setBackground(UITheme.SURFACE);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(UITheme.FONT_SMALL_BOLD);
        labelLbl.setForeground(UITheme.TEXT_SECONDARY);

        JPanel valRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        valRow.setBackground(UITheme.SURFACE);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accent);
        JLabel suffixLbl = new JLabel(suffix);
        suffixLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        suffixLbl.setForeground(accent);
        valRow.add(valueLabel);
        valRow.add(suffixLbl);

        textArea.add(labelLbl);
        textArea.add(Box.createVerticalStrut(4));
        textArea.add(valRow);

        card.add(textArea, BorderLayout.CENTER);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(0, 3));
        card.add(accentBar, BorderLayout.SOUTH);

        return card;
    }

    // ─── ATTENDANCE CARD ──────────────────────────────────────────────────────

    private JPanel buildAttendanceCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel("Attendance by Subject");
        title.setFont(UITheme.FONT_SUBHEADING);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        card.add(title, BorderLayout.NORTH);

        attTableModel = new DefaultTableModel(
            new Object[]{"Subject", "Attendance %", "Status"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(attTableModel);
        UITheme.styleTable(table);

        // Color-coded status column renderer
        table.getColumnModel().getColumn(2).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tbl, Object val,
                        boolean sel, boolean foc, int row, int col) {
                    Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                    String v = val == null ? "" : val.toString();
                    if (!sel) {
                        c.setForeground(v.startsWith("Low") ? UITheme.DANGER : UITheme.SUCCESS);
                        c.setFont(UITheme.FONT_SMALL_BOLD);
                    }
                    return c;
                }
            }
        );

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(UITheme.BORDER, 1, true));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ─── MARKS CARD ───────────────────────────────────────────────────────────

    private JPanel buildMarksCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel title = new JLabel("Exam Results");
        title.setFont(UITheme.FONT_SUBHEADING);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        card.add(title, BorderLayout.NORTH);

        marksTableModel = new DefaultTableModel(
            new Object[]{"Subject", "Exam", "Marks", "Grade"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(marksTableModel);
        UITheme.styleTable(table);

        // Color grade column
        table.getColumnModel().getColumn(3).setCellRenderer(
            new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable tbl, Object val,
                        boolean sel, boolean foc, int row, int col) {
                    Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                    String g = val == null ? "" : val.toString();
                    if (!sel) {
                        c.setForeground(switch (g) {
                            case "A+", "A" -> UITheme.SUCCESS;
                            case "B+", "B" -> UITheme.ACCENT;
                            case "C"       -> UITheme.WARNING;
                            default        -> UITheme.DANGER;
                        });
                        c.setFont(UITheme.FONT_BODY_BOLD);
                    }
                    return c;
                }
            }
        );

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(UITheme.BORDER, 1, true));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // ─── REFRESH ──────────────────────────────────────────────────────────────

    public void refresh() {
        int studentDbId = student.getStudentDbId();
        if (studentDbId <= 0) {
            statusLabel.setText("No student record linked to this account. Contact administrator.");
            statusLabel.setForeground(UITheme.WARNING);
            avgMarksVal.setText("—");
            attendanceVal.setText("—");
            gradeVal.setText("—");
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            double overallMarks, overallAtt;
            String grade;
            Map<String, Double> attMap;
            List<Marks> marksList;

            @Override
            protected Void doInBackground() {
                overallMarks = analyticsService.getOverallPerformance(studentDbId);
                overallAtt   = analyticsService.getOverallAttendance(studentDbId);
                grade        = analyticsService.getOverallGrade(studentDbId);
                attMap       = analyticsService.getAttendanceMapWithNames(studentDbId);
                marksList    = marksService.getMarksByStudent(studentDbId);
                return null;
            }

            @Override
            protected void done() {
                avgMarksVal.setText(String.format("%.1f", overallMarks));
                attendanceVal.setText(String.format("%.1f", overallAtt));
                gradeVal.setText(grade.isEmpty() ? "—" : grade);

                // Populate attendance table
                attTableModel.setRowCount(0);
                if (attMap.isEmpty()) {
                    attTableModel.addRow(new Object[]{"No attendance records", "—", "—"});
                } else {
                    attMap.forEach((subject, pct) -> {
                        String status = pct >= 75 ? "Good" : "Low ⚠";
                        attTableModel.addRow(new Object[]{
                            subject,
                            String.format("%.1f%%", pct),
                            status
                        });
                    });
                }

                // Populate marks table
                marksTableModel.setRowCount(0);
                if (marksList.isEmpty()) {
                    marksTableModel.addRow(new Object[]{"No marks recorded", "—", "—", "—"});
                } else {
                    for (Marks m : marksList) {
                        marksTableModel.addRow(new Object[]{
                            m.getSubjectName(),
                            m.getExamType(),
                            String.format("%.0f / %.0f (%.1f%%)", m.getMarksObtained(), m.getTotalMarks(), m.getPercentage()),
                            m.getGrade()
                        });
                    }
                }

                statusLabel.setText("Last updated: " + new SimpleDateFormat("hh:mm a").format(new Date()));
                statusLabel.setForeground(UITheme.TEXT_MUTED);
            }
        };
        worker.execute();
    }

    // ─── REPORT GENERATION ───────────────────────────────────────────────────

    private void generateReport() {
        int studentDbId = student.getStudentDbId();
        if (studentDbId <= 0) {
            JOptionPane.showMessageDialog(this,
                "No student record is linked to your account.\nContact the administrator.",
                "Report Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        statusLabel.setText("Generating your report...");
        statusLabel.setForeground(UITheme.ACCENT);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                return ReportGenerator.generateStudentReport(studentDbId, REPORTS_DIR);
            }
            @Override protected void done() {
                try {
                    String path = get();
                    if (path != null) {
                        statusLabel.setText("Report saved: " + path);
                        statusLabel.setForeground(UITheme.SUCCESS);
                        int choice = JOptionPane.showConfirmDialog(StudentPortalPanel.this,
                            "Your report has been generated.\n\nOpen it now?",
                            "Report Ready", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                        if (choice == JOptionPane.YES_OPTION) {
                            try { Desktop.getDesktop().open(new File(path)); }
                            catch (Exception ex) {
                                JOptionPane.showMessageDialog(StudentPortalPanel.this,
                                    "File saved at:\n" + path, "Open Manually", JOptionPane.INFORMATION_MESSAGE);
                            }
                        }
                    } else {
                        statusLabel.setText("Failed to generate report.");
                        statusLabel.setForeground(UITheme.DANGER);
                    }
                } catch (Exception ex) {
                    statusLabel.setText("Error: " + ex.getMessage());
                    statusLabel.setForeground(UITheme.DANGER);
                }
            }
        };
        worker.execute();
    }
}
