package com.acadpulse.ui;

import com.acadpulse.model.User;
import com.acadpulse.service.AnalyticsService;
import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

/**
 * DashboardPanel.java - Home screen shown after login.
 *
 * Content adapts to role:
 *  ADMIN   — full stats + all quick actions (Students, Attendance, Marks, Reports)
 *  TEACHER — stats + classroom quick actions (Attendance, Marks, Analytics, Reports)
 */
public class DashboardPanel extends JPanel {

    private final User            user;
    private final MainFrame       mainFrame;
    private final AnalyticsService analyticsService = new AnalyticsService();

    private JLabel totalStudentsValue;
    private JLabel totalClassesValue;
    private JLabel todayAbsentValue;
    private JLabel totalSubjectsValue;

    public DashboardPanel(User user, MainFrame mainFrame) {
        this.user      = user;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.PRIMARY_BG);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.PRIMARY_BG);
        content.setOpaque(false);

        // ─── Greeting ──────────────────────────────────────────────────────
        JPanel greetingRow = new JPanel(new BorderLayout());
        greetingRow.setOpaque(false);

        int hour = Integer.parseInt(new SimpleDateFormat("HH").format(new Date()));
        String greeting = hour < 12 ? "Good Morning" : hour < 17 ? "Good Afternoon" : "Good Evening";

        JLabel greetLbl = new JLabel(greeting + ", " + user.getFullName());
        greetLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        greetLbl.setForeground(UITheme.TEXT_PRIMARY);

        JLabel dateLbl  = new JLabel(new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date()));
        dateLbl.setFont(UITheme.FONT_BODY);
        dateLbl.setForeground(UITheme.TEXT_SECONDARY);

        // Role chip (top-right)
        Color roleColor = UITheme.getRoleColor(user.getRole());
        Color roleBg    = UITheme.getRoleLightColor(user.getRole());
        JLabel rolePill = new JLabel("  " + user.getRoleLabel() + " Access  ");
        rolePill.setFont(UITheme.FONT_SMALL_BOLD);
        rolePill.setForeground(roleColor);
        rolePill.setBackground(roleBg);
        rolePill.setOpaque(true);
        rolePill.setBorder(new EmptyBorder(5, 0, 5, 0));

        JPanel greetLeft = new JPanel();
        greetLeft.setLayout(new BoxLayout(greetLeft, BoxLayout.Y_AXIS));
        greetLeft.setOpaque(false);
        greetLeft.add(greetLbl);
        greetLeft.add(Box.createVerticalStrut(3));
        greetLeft.add(dateLbl);

        JPanel greetRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        greetRight.setOpaque(false);
        greetRight.add(rolePill);

        greetingRow.add(greetLeft,  BorderLayout.WEST);
        greetingRow.add(greetRight, BorderLayout.EAST);

        content.add(greetingRow);
        content.add(Box.createVerticalStrut(24));

        // ─── Stat Cards ────────────────────────────────────────────────────
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        totalStudentsValue = new JLabel("—");
        totalClassesValue  = new JLabel("—");
        todayAbsentValue   = new JLabel("—");
        totalSubjectsValue = new JLabel("—");

        statsRow.add(buildStatCard("Total Students",  totalStudentsValue, UITheme.ACCENT));
        statsRow.add(buildStatCard("Classes",         totalClassesValue,  UITheme.ADMIN_COLOR));
        statsRow.add(buildStatCard("Absent Today",    todayAbsentValue,   UITheme.DANGER));
        statsRow.add(buildStatCard("Total Subjects",  totalSubjectsValue, UITheme.SUCCESS));

        content.add(statsRow);
        content.add(Box.createVerticalStrut(28));

        // ─── Quick Actions ─────────────────────────────────────────────────
        JLabel actTitle = new JLabel("Quick Actions");
        actTitle.setFont(UITheme.FONT_HEADING);
        actTitle.setForeground(UITheme.TEXT_PRIMARY);
        content.add(actTitle);
        content.add(Box.createVerticalStrut(12));

        JPanel actionsRow = new JPanel(new GridLayout(1, user.isAdmin() ? 4 : 3, 14, 0));
        actionsRow.setOpaque(false);
        actionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        if (user.isAdmin()) {
            actionsRow.add(buildActionCard("Add Student",     "Register a new student",    UITheme.ACCENT,          "STUDENTS"));
            actionsRow.add(buildActionCard("Mark Attendance", "Record today's attendance", UITheme.STUDENT_COLOR,   "ATTENDANCE"));
            actionsRow.add(buildActionCard("Enter Marks",     "Record exam results",       UITheme.ADMIN_COLOR,     "MARKS"));
            actionsRow.add(buildActionCard("Reports",         "Generate HTML reports",     UITheme.WARNING,         "REPORTS"));
        } else {
            actionsRow.add(buildActionCard("Mark Attendance", "Record today's attendance", UITheme.STUDENT_COLOR,   "ATTENDANCE"));
            actionsRow.add(buildActionCard("Enter Marks",     "Record exam results",       UITheme.ADMIN_COLOR,     "MARKS"));
            actionsRow.add(buildActionCard("Reports",         "Generate class reports",    UITheme.WARNING,         "REPORTS"));
        }

        content.add(actionsRow);
        content.add(Box.createVerticalStrut(24));

        // ─── Info Banner ───────────────────────────────────────────────────
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(UITheme.ACCENT_LIGHT);
        banner.setBorder(new CompoundBorder(
            new LineBorder(new Color(147, 197, 253), 1, true),
            new EmptyBorder(14, 18, 14, 18)
        ));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        String tip = user.isAdmin()
            ? "<html><b>Tip:</b>  Use <b>Analytics</b> to identify weak subjects per student.  " +
              "Attendance below <b>75%</b> triggers an alert in reports.  " +
              "Reports are exported as <b>HTML</b> files.</html>"
            : "<html><b>Tip:</b>  Use <b>Analytics</b> to monitor class performance.  " +
              "Students with attendance below <b>75%</b> will be flagged.  " +
              "Generate per-student or class reports from the <b>Reports</b> tab.</html>";

        JLabel bannerText = new JLabel(tip);
        bannerText.setFont(UITheme.FONT_BODY);
        bannerText.setForeground(new Color(30, 64, 175));
        banner.add(bannerText);
        content.add(banner);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
    }

    // ─── STAT CARD ────────────────────────────────────────────────────────────

    private JPanel buildStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(18, 20, 18, 20)
        ));

        JPanel textArea = new JPanel();
        textArea.setLayout(new BoxLayout(textArea, BoxLayout.Y_AXIS));
        textArea.setBackground(UITheme.SURFACE);

        JLabel labelLbl = new JLabel(label.toUpperCase());
        labelLbl.setFont(UITheme.FONT_SMALL_BOLD);
        labelLbl.setForeground(UITheme.TEXT_SECONDARY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(accent);

        textArea.add(labelLbl);
        textArea.add(Box.createVerticalStrut(6));
        textArea.add(valueLabel);

        card.add(textArea, BorderLayout.CENTER);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(0, 3));
        card.add(accentBar, BorderLayout.SOUTH);

        return card;
    }

    // ─── ACTION CARD ─────────────────────────────────────────────────────────

    private JPanel buildActionCard(String title, String subtitle, Color color, String panelName) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.SURFACE);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel textArea = new JPanel();
        textArea.setLayout(new BoxLayout(textArea, BoxLayout.Y_AXIS));
        textArea.setBackground(UITheme.SURFACE);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SUBHEADING);
        titleLbl.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(UITheme.FONT_SMALL);
        subLbl.setForeground(UITheme.TEXT_SECONDARY);

        textArea.add(titleLbl);
        textArea.add(Box.createVerticalStrut(4));
        textArea.add(subLbl);

        card.add(textArea, BorderLayout.CENTER);

        JPanel colorBar = new JPanel();
        colorBar.setBackground(color);
        colorBar.setPreferredSize(new Dimension(0, 3));
        card.add(colorBar, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            final Color normal = UITheme.SURFACE;
            final Color hover  = UITheme.PRIMARY_BG;

            public void mouseClicked(MouseEvent e) { mainFrame.showPanel(panelName); }
            public void mouseEntered(MouseEvent e) {
                card.setBackground(hover); textArea.setBackground(hover);
                card.setBorder(new CompoundBorder(
                    new LineBorder(color, 1, true), new EmptyBorder(16, 18, 16, 18)
                ));
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(normal); textArea.setBackground(normal);
                card.setBorder(new CompoundBorder(
                    new LineBorder(UITheme.BORDER, 1, true), new EmptyBorder(16, 18, 16, 18)
                ));
            }
        });

        return card;
    }

    // ─── REFRESH ─────────────────────────────────────────────────────────────

    public void refreshStats() {
        SwingWorker<Map<String, Integer>, Void> worker = new SwingWorker<>() {
            @Override
            protected Map<String, Integer> doInBackground() {
                return analyticsService.getDashboardStats();
            }
            @Override
            protected void done() {
                try {
                    Map<String, Integer> stats = get();
                    totalStudentsValue.setText(String.valueOf(stats.getOrDefault("totalStudents", 0)));
                    totalClassesValue.setText (String.valueOf(stats.getOrDefault("totalClasses",  0)));
                    todayAbsentValue.setText  (String.valueOf(stats.getOrDefault("todayAbsent",   0)));
                    totalSubjectsValue.setText(String.valueOf(stats.getOrDefault("totalSubjects", 0)));
                } catch (Exception e) {
                    System.err.println("[Dashboard] Error refreshing stats: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
}
