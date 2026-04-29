package com.acadpulse.ui;

import com.acadpulse.model.Student;
import com.acadpulse.service.AnalyticsService;
import com.acadpulse.service.StudentService;
import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * AnalyticsPanel.java - Performance Analytics & Intelligence Engine.
 *
 * FEATURES:
 *  1. Student selector dropdown
 *  2. Summary cards (overall %, grade, attendance %)
 *  3. Subject-wise marks bar chart (drawn with Java2D)
 *  4. Attendance bar chart per subject
 *  5. Smart alerts: weak subjects, low attendance, strong subjects
 *
 * NOTE: Charts are drawn using Java2D (no external library needed).
 * This is a custom bar chart implementation that works anywhere.
 */
public class AnalyticsPanel extends JPanel {

    private final AnalyticsService analyticsService = new AnalyticsService();
    private final StudentService   studentService   = new StudentService();

    private JComboBox<Student> studentCombo;
    private JPanel             mainContent;   // Updated on student selection
    private JScrollPane        contentScroll;

    public AnalyticsPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        // ─── Title ──────────────────────────────────────────────────────────
        JLabel title = UITheme.titleLabel("📊  Performance Analytics");
        JLabel sub   = new JLabel("Select a student to view their detailed performance analysis.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        JPanel titleBar = new JPanel();
        titleBar.setLayout(new BoxLayout(titleBar, BoxLayout.Y_AXIS));
        titleBar.setOpaque(false);
        titleBar.add(title);
        titleBar.add(sub);
        add(titleBar, BorderLayout.NORTH);

        // ─── Student Selector Bar ──────────────────────────────────────────
        JPanel selectorBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        selectorBar.setBackground(Color.WHITE);
        selectorBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
            new EmptyBorder(4, 14, 4, 14)
        ));

        JLabel selectLabel = new JLabel("🎓  Select Student:");
        selectLabel.setFont(UITheme.FONT_BODY_BOLD);
        selectLabel.setForeground(UITheme.TEXT_PRIMARY);

        studentCombo = new JComboBox<>();
        studentCombo.setFont(UITheme.FONT_BODY);
        studentCombo.setPreferredSize(new Dimension(260, 36));
        loadStudents();

        JButton analyzeBtn = UITheme.primaryButton("📊 Analyze");
        analyzeBtn.setPreferredSize(new Dimension(130, 36));
        analyzeBtn.addActionListener(e -> showAnalytics());

        selectorBar.add(selectLabel);
        selectorBar.add(studentCombo);
        selectorBar.add(analyzeBtn);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.setBorder(new EmptyBorder(14, 0, 0, 0));
        topSection.add(selectorBar, BorderLayout.NORTH);
        add(topSection, BorderLayout.CENTER);

        // Content area (placeholder until student is selected)
        mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(UITheme.BG_LIGHT);
        mainContent.setBorder(new EmptyBorder(16, 0, 16, 0));

        JLabel placeholder = new JLabel("👆  Select a student above and click Analyze.");
        placeholder.setFont(UITheme.FONT_HEADING);
        placeholder.setForeground(UITheme.TEXT_SECONDARY);
        placeholder.setAlignmentX(Component.CENTER_ALIGNMENT);
        placeholder.setBorder(new EmptyBorder(60, 0, 0, 0));
        mainContent.add(placeholder);

        contentScroll = new JScrollPane(mainContent);
        contentScroll.setBorder(null);
        contentScroll.setOpaque(false);
        contentScroll.getViewport().setOpaque(false);
        topSection.add(contentScroll, BorderLayout.CENTER);
    }

    /** Loads all students into the combo box. */
    public void refreshStudentList() {
        loadStudents();
    }

    private void loadStudents() {
        studentCombo.removeAllItems();
        studentService.getAllStudents().forEach(studentCombo::addItem);
    }

    /** Shows analytics for the selected student. */
    private void showAnalytics() {
        Student student = (Student) studentCombo.getSelectedItem();
        if (student == null) {
            JOptionPane.showMessageDialog(this,
                "No students found. Please add students first.",
                "No Data", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        mainContent.removeAll();

        // ─── Summary Cards ──────────────────────────────────────────────────
        double overallMarks = analyticsService.getOverallPerformance(student.getId());
        double overallAtt   = analyticsService.getOverallAttendance(student.getId());
        String grade        = analyticsService.getOverallGrade(student.getId());

        JPanel summaryRow = new JPanel(new GridLayout(1, 3, 16, 0));
        summaryRow.setOpaque(false);
        summaryRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        summaryRow.add(makeSummaryCard("Overall Marks", String.format("%.1f%%", overallMarks), UITheme.ACCENT));
        summaryRow.add(makeSummaryCard("Overall Attendance", String.format("%.1f%%", overallAtt),
            overallAtt >= 75 ? UITheme.SUCCESS : UITheme.DANGER));
        summaryRow.add(makeSummaryCard("Final Grade", grade,
            grade.startsWith("A") ? UITheme.SUCCESS : grade.equals("F") ? UITheme.DANGER : UITheme.WARNING));
        mainContent.add(summaryRow);
        mainContent.add(Box.createVerticalStrut(20));

        // ─── Marks Bar Chart ────────────────────────────────────────────────
        Map<String, Double> marksAvg = analyticsService.getSubjectWiseAverageForStudent(student.getId());
        if (!marksAvg.isEmpty()) {
            mainContent.add(makeSectionHeader("📈  Subject-wise Marks Average"));
            mainContent.add(Box.createVerticalStrut(8));
            BarChartPanel marksChart = new BarChartPanel(marksAvg, "Average %", UITheme.ACCENT);
            marksChart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            mainContent.add(marksChart);
            mainContent.add(Box.createVerticalStrut(20));
        }

        // ─── Attendance Chart ────────────────────────────────────────────────
        Map<String, Double> attMap = analyticsService.getAttendanceMapWithNames(student.getId());
        if (!attMap.isEmpty()) {
            mainContent.add(makeSectionHeader("📋  Subject-wise Attendance"));
            mainContent.add(Box.createVerticalStrut(8));
            BarChartPanel attChart = new BarChartPanel(attMap, "Attendance %", UITheme.SUCCESS);
            attChart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            // Draw 75% threshold line
            attChart.setThresholdLine(75.0);
            mainContent.add(attChart);
            mainContent.add(Box.createVerticalStrut(20));
        }

        // ─── Smart Alerts ───────────────────────────────────────────────────
        List<String> alerts = analyticsService.generateAlerts(student.getId());
        mainContent.add(makeSectionHeader("🔔  Smart Alerts & Recommendations"));
        mainContent.add(Box.createVerticalStrut(8));

        JPanel alertsPanel = new JPanel();
        alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));
        alertsPanel.setBackground(Color.WHITE);
        alertsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
            new EmptyBorder(12, 16, 12, 16)
        ));
        alertsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        for (String alert : alerts) {
            JLabel alertLabel = new JLabel(alert);
            alertLabel.setFont(UITheme.FONT_BODY);
            Color fgColor = alert.contains("LOW") || alert.contains("WEAK") ? UITheme.DANGER
                          : alert.contains("EXCELLENT") ? UITheme.SUCCESS
                          : UITheme.TEXT_PRIMARY;
            alertLabel.setForeground(fgColor);
            alertLabel.setBorder(new EmptyBorder(3, 0, 3, 0));
            alertsPanel.add(alertLabel);
        }
        mainContent.add(alertsPanel);

        mainContent.revalidate();
        mainContent.repaint();
    }

    // ─── Helper UI Builders ───────────────────────────────────────────────────

    private JPanel makeSummaryCard(String label, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
            new EmptyBorder(14, 20, 14, 20)
        ));

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valLabel.setForeground(color);
        valLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(lbl);
        return card;
    }

    private JLabel makeSectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_HEADING);
        label.setForeground(UITheme.TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Inner class: BarChartPanel
    // A custom Java2D-drawn bar chart (no external libraries needed!)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * BarChartPanel - Draws a horizontal bar chart using Java2D.
     *
     * Each bar represents one subject.
     * The bar's width shows the percentage (out of 100).
     * Color-coded: red < 50%, yellow < 75%, green ≥ 75%.
     *
     * PHASE 8 EXTRA: Graph feature implemented here.
     */
    static class BarChartPanel extends JPanel {

        private final Map<String, Double> data;
        private final String              axisLabel;
        private final Color               defaultColor;
        private double                    thresholdLine = -1; // -1 means no threshold line

        public BarChartPanel(Map<String, Double> data, String axisLabel, Color defaultColor) {
            this.data         = data;
            this.axisLabel    = axisLabel;
            this.defaultColor = defaultColor;
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
                new EmptyBorder(12, 16, 12, 16)
            ));
            setPreferredSize(new Dimension(600, data.size() * 36 + 40));
        }

        public void setThresholdLine(double threshold) {
            this.thresholdLine = threshold;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (data == null || data.isEmpty()) return;

            int padding     = 16;
            int labelWidth  = 160; // Width reserved for subject names
            int barHeight   = 22;
            int rowHeight   = 34;
            int maxBarWidth = getWidth() - labelWidth - padding * 2 - 60;
            int startY      = padding + 10;

            // Draw axis label
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.drawString(axisLabel, labelWidth + padding, startY - 4);

            int row = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                int y      = startY + (row * rowHeight);
                double pct = Math.min(100, Math.max(0, entry.getValue()));
                int barW   = (int) (pct / 100.0 * maxBarWidth);

                // Subject name
                g2.setFont(UITheme.FONT_BODY);
                g2.setColor(UITheme.TEXT_PRIMARY);
                String name = entry.getKey();
                if (name.length() > 18) name = name.substring(0, 17) + "…";
                g2.drawString(name, padding, y + barHeight - 4);

                // Bar background (light grey track)
                g2.setColor(new Color(235, 240, 248));
                g2.fillRoundRect(labelWidth + padding, y, maxBarWidth, barHeight, 6, 6);

                // Bar fill — color by percentage
                Color barColor;
                if (pct >= 75) barColor = new Color(40, 167, 69);   // Green
                else if (pct >= 50) barColor = new Color(255, 193, 7); // Yellow
                else barColor = new Color(220, 53, 69);               // Red

                if (barW > 0) {
                    g2.setColor(barColor);
                    g2.fillRoundRect(labelWidth + padding, y, barW, barHeight, 6, 6);
                }

                // Percentage label at end of bar
                g2.setFont(UITheme.FONT_BODY_BOLD);
                g2.setColor(UITheme.TEXT_PRIMARY);
                g2.drawString(String.format("%.1f%%", pct),
                    labelWidth + padding + maxBarWidth + 6, y + barHeight - 4);

                row++;
            }

            // Draw threshold line (e.g., 75% attendance minimum)
            if (thresholdLine > 0) {
                int threshX = labelWidth + padding + (int) (thresholdLine / 100.0 * maxBarWidth);
                int totalH  = startY + row * rowHeight;
                g2.setColor(new Color(220, 53, 69, 160));
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                    0, new float[]{5, 4}, 0));
                g2.drawLine(threshX, startY, threshX, totalH);
                g2.setFont(UITheme.FONT_SMALL);
                g2.setColor(UITheme.DANGER);
                g2.setStroke(new BasicStroke(1));
                g2.drawString("75% Min", threshX + 3, startY + 10);
            }
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(600, Math.max(100, data.size() * 34 + 50));
        }
    }
}
