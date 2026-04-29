package com.acadpulse.ui;

import com.acadpulse.model.Student;
import com.acadpulse.model.User;
import com.acadpulse.service.StudentService;
import com.acadpulse.util.ReportGenerator;
import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

/**
 * ReportPanel.java - Report Generation Screen.
 *
 * Role-based access:
 *  ADMIN   — Individual student, class, and full-school reports
 *  TEACHER — Individual student and class reports only
 *
 * Reports are exported as HTML files that open in the default browser.
 */
public class ReportPanel extends JPanel {

    private final StudentService studentService = new StudentService();
    private final User           currentUser;

    private JComboBox<Student> studentCombo;
    private JComboBox<String>  classCombo;
    private JTextArea          previewArea;
    private JLabel             statusLabel;

    private static final String REPORTS_DIR = "reports";

    public ReportPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        setBackground(UITheme.PRIMARY_BG);
        setBorder(new EmptyBorder(22, 26, 22, 26));
        buildUI();
    }

    public ReportPanel() { this(null); }

    // ─── UI BUILD ────────────────────────────────────────────────────────────

    private void buildUI() {
        JLabel title = UITheme.titleLabel("Generate Reports");
        JLabel sub   = new JLabel("Export student performance data as HTML reports.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);

        JPanel titleBar = new JPanel();
        titleBar.setLayout(new BoxLayout(titleBar, BoxLayout.Y_AXIS));
        titleBar.setOpaque(false);
        titleBar.add(title);
        titleBar.add(sub);
        add(titleBar, BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(16, 0));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(16, 0, 0, 0));
        main.add(buildOptionsPanel(), BorderLayout.WEST);
        main.add(buildPreviewPanel(), BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);

        statusLabel = new JLabel("Select a report type and click Generate.");
        statusLabel.setFont(UITheme.FONT_BODY);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);
        statusLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        add(statusLabel, BorderLayout.SOUTH);
    }

    // ─── OPTIONS PANEL ────────────────────────────────────────────────────────

    private JPanel buildOptionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.SURFACE);
        panel.setPreferredSize(new Dimension(300, 0));
        panel.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        boolean isAdmin = (currentUser == null || currentUser.isAdmin());

        // ─ Section 1: Individual Student Report ──────────────────────────────
        addSectionHeader(panel, "Individual Student Report");
        addSectionDesc(panel, "<html>Full report: marks, attendance,<br>grade, and analytics alerts.</html>");

        JLabel studentLbl = UITheme.fieldLabel("Select Student:");
        studentLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(studentLbl);
        panel.add(Box.createVerticalStrut(4));

        studentCombo = new JComboBox<>();
        studentCombo.setFont(UITheme.FONT_BODY);
        studentCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.FIELD_HEIGHT));
        loadStudents();
        panel.add(studentCombo);
        panel.add(Box.createVerticalStrut(12));

        JButton genStudentBtn = UITheme.primaryButton("Generate Student Report");
        genStudentBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        genStudentBtn.addActionListener(e -> generateStudentReport());
        panel.add(genStudentBtn);

        // ─ Section 2: Class Report ────────────────────────────────────────────
        panel.add(Box.createVerticalStrut(20));
        addDivider(panel);
        panel.add(Box.createVerticalStrut(16));
        addSectionHeader(panel, "Class Report");
        addSectionDesc(panel, "<html>All students in a class with<br>their avg marks and attendance.</html>");

        JLabel classLbl = UITheme.fieldLabel("Select Class:");
        classLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(classLbl);
        panel.add(Box.createVerticalStrut(4));

        classCombo = UITheme.styledCombo();
        classCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.FIELD_HEIGHT));
        loadClasses();
        panel.add(classCombo);
        panel.add(Box.createVerticalStrut(12));

        JButton genClassBtn = UITheme.primaryButton("Generate Class Report");
        genClassBtn.setBackground(UITheme.TEACHER_COLOR);
        genClassBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { genClassBtn.setBackground(UITheme.TEACHER_DARK); }
            public void mouseExited(java.awt.event.MouseEvent e)  { genClassBtn.setBackground(UITheme.TEACHER_COLOR); }
        });
        genClassBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        genClassBtn.addActionListener(e -> generateClassReport());
        panel.add(genClassBtn);

        // ─ Section 3: Full School Report — ADMIN only ─────────────────────────
        if (isAdmin) {
            panel.add(Box.createVerticalStrut(20));
            addDivider(panel);
            panel.add(Box.createVerticalStrut(16));
            addSectionHeader(panel, "Full School Report");
            addSectionDesc(panel, "<html>All classes and all students<br>in one comprehensive report.</html>");
            panel.add(Box.createVerticalStrut(12));

            JButton genAllBtn = UITheme.primaryButton("Generate Full Report");
            genAllBtn.setBackground(UITheme.ADMIN_COLOR);
            genAllBtn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { genAllBtn.setBackground(UITheme.ADMIN_DARK); }
                public void mouseExited(java.awt.event.MouseEvent e)  { genAllBtn.setBackground(UITheme.ADMIN_COLOR); }
            });
            genAllBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
            genAllBtn.addActionListener(e -> generateFullReport());
            panel.add(genAllBtn);
        }

        panel.add(Box.createVerticalGlue());
        panel.add(Box.createVerticalStrut(20));
        addDivider(panel);
        panel.add(Box.createVerticalStrut(12));

        JButton openFolderBtn = UITheme.secondaryButton("Open Reports Folder");
        openFolderBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        openFolderBtn.addActionListener(e -> openReportsFolder());
        panel.add(openFolderBtn);

        return panel;
    }

    private void addSectionHeader(JPanel panel, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UITheme.FONT_SUBHEADING);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(6));
    }

    private void addSectionDesc(JPanel panel, String html) {
        JLabel lbl = new JLabel(html);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(10));
    }

    private void addDivider(JPanel panel) {
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        panel.add(sep);
    }

    // ─── PREVIEW PANEL ────────────────────────────────────────────────────────

    private JPanel buildPreviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel previewTitle = new JLabel("Report Preview");
        previewTitle.setFont(UITheme.FONT_HEADING);
        previewTitle.setForeground(UITheme.TEXT_PRIMARY);
        previewTitle.setBorder(new EmptyBorder(0, 0, 12, 0));
        panel.add(previewTitle, BorderLayout.NORTH);

        previewArea = new JTextArea();
        previewArea.setFont(UITheme.FONT_MONO);
        previewArea.setEditable(false);
        previewArea.setBackground(UITheme.PRIMARY_BG);
        previewArea.setForeground(UITheme.TEXT_PRIMARY);
        previewArea.setBorder(new EmptyBorder(12, 14, 12, 14));
        previewArea.setText(
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "                 ACADPULSE REPORT GENERATOR\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
            "  Select a report type from the left panel and\n" +
            "  click Generate.\n\n" +
            "  Reports are saved as HTML files in the 'reports'\n" +
            "  folder and can be opened in any web browser.\n\n" +
            "  AVAILABLE REPORTS:\n" +
            "  ──────────────────\n" +
            "  • Individual Student Report\n" +
            "    Marks, attendance, grade & smart alerts\n\n" +
            "  • Class Report\n" +
            "    All students in one class with summaries\n\n" +
            "  • Full School Report  (Admin only)\n" +
            "    Every student across all classes\n\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n"
        );

        JScrollPane scroll = new JScrollPane(previewArea);
        scroll.setBorder(new LineBorder(UITheme.BORDER, 1, true));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ─── REPORT ACTIONS ──────────────────────────────────────────────────────

    private void generateStudentReport() {
        Student student = (Student) studentCombo.getSelectedItem();
        if (student == null) {
            showStatus("Please add students first.", UITheme.WARNING);
            return;
        }
        showStatus("Generating report for " + student.getName() + "...", UITheme.ACCENT);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                return ReportGenerator.generateStudentReport(student.getId(), REPORTS_DIR);
            }
            @Override protected void done() {
                try {
                    String path = get();
                    if (path != null) {
                        showStatus("Report saved: " + path, UITheme.SUCCESS);
                        showReportInPreview(path);
                        offerToOpen(path);
                    } else {
                        showStatus("Failed to generate report.", UITheme.DANGER);
                    }
                } catch (Exception ex) {
                    showStatus("Error: " + ex.getMessage(), UITheme.DANGER);
                }
            }
        };
        worker.execute();
    }

    private void generateClassReport() {
        String className = (String) classCombo.getSelectedItem();
        if (className == null) { showStatus("No classes available.", UITheme.WARNING); return; }
        showStatus("Generating class report for " + className + "...", UITheme.ACCENT);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                return ReportGenerator.generateClassReport(className, REPORTS_DIR);
            }
            @Override protected void done() {
                try {
                    String path = get();
                    if (path != null) {
                        showStatus("Class report saved: " + path, UITheme.SUCCESS);
                        showReportInPreview(path);
                        offerToOpen(path);
                    } else {
                        showStatus("Failed to generate report.", UITheme.DANGER);
                    }
                } catch (Exception ex) {
                    showStatus("Error: " + ex.getMessage(), UITheme.DANGER);
                }
            }
        };
        worker.execute();
    }

    private void generateFullReport() {
        showStatus("Generating full school report...", UITheme.ACCENT);
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override protected String doInBackground() {
                return ReportGenerator.generateClassReport(null, REPORTS_DIR);
            }
            @Override protected void done() {
                try {
                    String path = get();
                    if (path != null) {
                        showStatus("Full report saved: " + path, UITheme.SUCCESS);
                        showReportInPreview(path);
                        offerToOpen(path);
                    } else {
                        showStatus("Failed to generate report.", UITheme.DANGER);
                    }
                } catch (Exception ex) {
                    showStatus("Error: " + ex.getMessage(), UITheme.DANGER);
                }
            }
        };
        worker.execute();
    }

    private void showReportInPreview(String filePath) {
        try {
            String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath)));
            previewArea.setText(content);
            previewArea.setCaretPosition(0);
        } catch (Exception e) {
            previewArea.setText("Could not load preview:\n" + e.getMessage());
        }
    }

    private void offerToOpen(String path) {
        int choice = JOptionPane.showConfirmDialog(this,
            "Report generated successfully.\n\nOpen it now?",
            "Report Ready", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try { Desktop.getDesktop().open(new File(path)); }
            catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Could not open automatically.\nFind it at:\n" + path,
                    "Open Manually", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void openReportsFolder() {
        try {
            File dir = new File(REPORTS_DIR);
            if (!dir.exists()) dir.mkdirs();
            Desktop.getDesktop().open(dir);
        } catch (Exception e) {
            showStatus("Folder: " + new File(REPORTS_DIR).getAbsolutePath(), UITheme.WARNING);
        }
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    public void refreshStudentList() {
        loadStudents();
        loadClasses();
    }

    private void loadStudents() {
        studentCombo.removeAllItems();
        studentService.getAllStudents().forEach(studentCombo::addItem);
    }

    private void loadClasses() {
        if (classCombo == null) return;
        classCombo.removeAllItems();
        studentService.getDistinctClasses().forEach(classCombo::addItem);
        if (classCombo.getItemCount() == 0) {
            for (String c : new String[]{"Class 10", "Class 11"}) classCombo.addItem(c);
        }
    }
}
