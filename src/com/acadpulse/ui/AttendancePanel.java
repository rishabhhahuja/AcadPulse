package com.acadpulse.ui;

import com.acadpulse.dao.SubjectDAO;
import com.acadpulse.model.Attendance;
import com.acadpulse.model.Student;
import com.acadpulse.model.Subject;
import com.acadpulse.model.User;
import com.acadpulse.service.AttendanceService;
import com.acadpulse.service.StudentService;
import com.acadpulse.util.UITheme;
import com.acadpulse.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * AttendancePanel.java - Mark and view student attendance.
 *
 * HOW IT WORKS:
 *  1. Teacher selects a CLASS and SUBJECT
 *  2. Selects a DATE (defaults to today)
 *  3. Clicks "Load Students" button
 *  4. The table shows all students for that class
 *  5. Teacher clicks each row to toggle PRESENT / ABSENT / LATE
 *  6. Clicks "Save All Attendance" to save to database
 *
 * ATTENDANCE STATUS COLORS:
 *  PRESENT → Green
 *  ABSENT  → Red
 *  LATE    → Orange/Yellow
 */
public class AttendancePanel extends JPanel {

    private final AttendanceService attendanceService = new AttendanceService();
    private final StudentService    studentService    = new StudentService();
    private final SubjectDAO        subjectDAO        = new SubjectDAO();
    private final User              loggedInUser;

    // Filter controls
    private JComboBox<String>  classCombo;
    private JComboBox<Subject> subjectCombo;
    private JTextField         dateField;
    private JButton            loadButton, saveButton;

    // Attendance table
    private JTable          attTable;
    private DefaultTableModel tableModel;

    // Status label at the bottom
    private JLabel statusLabel;

    // Loaded students for current session
    private List<Student> loadedStudents;

    public AttendancePanel(User user) {
        this.loggedInUser = user;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        // ─── Page Title ────────────────────────────────────────────────────
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleBar.setOpaque(false);
        JLabel title = UITheme.titleLabel("📋  Mark Attendance");
        JLabel sub   = new JLabel("  — Select class, subject, and date, then toggle present/absent.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        titleBar.add(title);
        titleBar.add(sub);
        add(titleBar, BorderLayout.NORTH);

        // ─── Main Content ──────────────────────────────────────────────────
        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(16, 0, 0, 0));

        mainPanel.add(buildFilterBar(),   BorderLayout.NORTH);
        mainPanel.add(buildTablePanel(),  BorderLayout.CENTER);
        mainPanel.add(buildStatusBar(),   BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    // ─── Filter Bar: class, subject, date selectors ───────────────────────────

    private JPanel buildFilterBar() {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 8));

        // Class selector
        card.add(makeLabel("Class:"));
        classCombo = UITheme.styledCombo();
        classCombo.setPreferredSize(new Dimension(140, 34));
        populateClassCombo();
        card.add(classCombo);

        // Subject selector
        card.add(makeLabel("Subject:"));
        subjectCombo = new JComboBox<>();
        subjectCombo.setFont(UITheme.FONT_BODY);
        subjectCombo.setPreferredSize(new Dimension(220, 34));
        card.add(subjectCombo);

        // Date selector
        card.add(makeLabel("Date:"));
        dateField = UITheme.styledField(10);
        dateField.setText(ValidationUtil.today()); // Default: today
        dateField.setPreferredSize(new Dimension(130, 34));
        dateField.setToolTipText("Format: YYYY-MM-DD, e.g. 2024-06-15");
        card.add(dateField);

        // Load button
        loadButton = UITheme.primaryButton("📂 Load Students");
        loadButton.setPreferredSize(new Dimension(160, 36));
        card.add(loadButton);

        // Today shortcut button
        JButton todayBtn = UITheme.secondaryButton("Today");
        todayBtn.setPreferredSize(new Dimension(80, 36));
        todayBtn.addActionListener(e -> dateField.setText(ValidationUtil.today()));
        card.add(todayBtn);

        // Wire up: when class changes, reload subjects
        classCombo.addActionListener(e -> populateSubjectCombo());
        loadButton.addActionListener(e -> loadStudents());

        populateSubjectCombo();
        return card;
    }

    // ─── Attendance Table ──────────────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(0, 12));

        // Helper text
        JLabel hint = new JLabel(
            "💡 Click a student row to toggle status: PRESENT → ABSENT → LATE → PRESENT"
        );
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        card.add(hint, BorderLayout.NORTH);

        // Table setup
        String[] cols = {"#", "Student ID", "Name", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        attTable = new JTable(tableModel);
        UITheme.styleTable(attTable);

        // Custom renderer to color rows by attendance status
        attTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    String status = (String) tableModel.getValueAt(row, 3);
                    if ("PRESENT".equals(status)) {
                        c.setBackground(new Color(236, 252, 240));
                    } else if ("ABSENT".equals(status)) {
                        c.setBackground(new Color(255, 238, 238));
                    } else if ("LATE".equals(status)) {
                        c.setBackground(new Color(255, 250, 225));
                    } else {
                        c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.BG_LIGHT);
                    }
                }
                ((JLabel) c).setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        // Column widths
        attTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        attTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        attTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        attTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        // Click row to cycle through statuses
        attTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = attTable.getSelectedRow();
                if (row >= 0) {
                    String current = (String) tableModel.getValueAt(row, 3);
                    String next = switch (current) {
                        case "PRESENT" -> "ABSENT";
                        case "ABSENT"  -> "LATE";
                        default        -> "PRESENT";
                    };
                    tableModel.setValueAt(next, row, 3);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(attTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true));
        card.add(scroll, BorderLayout.CENTER);

        // Bulk action buttons
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonRow.setOpaque(false);

        JButton markAllPresent = UITheme.primaryButton("✅ All Present");
        markAllPresent.addActionListener(e -> setAllStatus("PRESENT"));
        JButton markAllAbsent = UITheme.dangerButton("❌ All Absent");
        markAllAbsent.addActionListener(e -> setAllStatus("ABSENT"));
        saveButton = UITheme.primaryButton("💾 Save All");
        saveButton.setPreferredSize(new Dimension(130, 36));
        saveButton.setBackground(UITheme.SUCCESS);
        saveButton.addActionListener(e -> saveAttendance());

        buttonRow.add(markAllPresent);
        buttonRow.add(markAllAbsent);
        buttonRow.add(Box.createHorizontalStrut(40));
        buttonRow.add(saveButton);

        card.add(buttonRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setOpaque(false);
        statusLabel = new JLabel("Select class, subject, and date, then click Load Students.");
        statusLabel.setFont(UITheme.FONT_BODY);
        statusLabel.setForeground(UITheme.TEXT_SECONDARY);
        bar.add(statusLabel);
        return bar;
    }

    // ─── Logic ───────────────────────────────────────────────────────────────

    /** Loads students for the selected class into the table, defaulting to PRESENT. */
    private void loadStudents() {
        String className = (String) classCombo.getSelectedItem();
        Subject subject  = (Subject) subjectCombo.getSelectedItem();
        String date      = dateField.getText().trim();

        if (className == null || subject == null) {
            showStatus("Please select a class and subject.", UITheme.DANGER);
            return;
        }
        if (!ValidationUtil.isValidDate(date)) {
            showStatus("❌ Invalid date format. Use YYYY-MM-DD (e.g., 2024-06-15).", UITheme.DANGER);
            return;
        }

        loadedStudents = studentService.getStudentsByClass(className);
        if (loadedStudents.isEmpty()) {
            showStatus("⚠ No students found for " + className + ". Add students first.", UITheme.WARNING);
            tableModel.setRowCount(0);
            return;
        }

        // Get any existing attendance for this date+subject
        List<Attendance> existing = attendanceService.getAttendanceByDateAndSubject(date, subject.getId());

        tableModel.setRowCount(0);
        int counter = 1;
        for (Student s : loadedStudents) {
            // Default status is PRESENT
            String status = "PRESENT";
            // Check if there's already a record saved for this student
            for (Attendance a : existing) {
                if (a.getStudentId() == s.getId()) {
                    status = a.getStatus();
                    break;
                }
            }
            tableModel.addRow(new Object[]{counter++, s.getStudentId(), s.getName(), status});
        }

        showStatus("✅ Loaded " + loadedStudents.size() + " students for " +
                   className + " — " + subject.getSubjectName() + " on " + date +
                   ". Click rows to toggle status.", UITheme.SUCCESS);
    }

    /** Saves all attendance records from the table to the database. */
    private void saveAttendance() {
        if (loadedStudents == null || loadedStudents.isEmpty()) {
            showStatus("⚠ No students loaded. Click Load Students first.", UITheme.WARNING);
            return;
        }

        Subject subject = (Subject) subjectCombo.getSelectedItem();
        String  date    = dateField.getText().trim();

        if (subject == null || !ValidationUtil.isValidDate(date)) {
            showStatus("❌ Missing subject or invalid date.", UITheme.DANGER);
            return;
        }

        int saved = 0, failed = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String status    = (String) tableModel.getValueAt(i, 3);
            Student student  = loadedStudents.get(i);

            Attendance att = new Attendance(student.getId(), subject.getId(), date, status);
            att.setMarkedBy(loggedInUser.getId());

            if (attendanceService.markAttendance(att)) saved++;
            else failed++;
        }

        if (failed == 0) {
            showStatus("✅ Attendance saved for all " + saved + " students!", UITheme.SUCCESS);
            JOptionPane.showMessageDialog(this,
                "✅ Attendance saved successfully for " + saved + " students!",
                "Saved", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showStatus("⚠ Saved " + saved + ", Failed " + failed + " records.", UITheme.WARNING);
        }
    }

    /** Sets all rows in the table to the same status. */
    private void setAllStatus(String status) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt(status, i, 3);
        }
    }

    /** Fills the class combo box from DB. */
    private void populateClassCombo() {
        classCombo.removeAllItems();
        List<String> classes = subjectDAO.getDistinctClasses();
        if (classes.isEmpty()) {
            for (String c : new String[]{"Class 9", "Class 10", "Class 11", "Class 12"}) {
                classCombo.addItem(c);
            }
        } else {
            classes.forEach(classCombo::addItem);
        }
    }

    /** Fills the subject combo box based on the selected class. */
    private void populateSubjectCombo() {
        subjectCombo.removeAllItems();
        String cls = (String) classCombo.getSelectedItem();
        if (cls == null) return;
        List<Subject> subjects = subjectDAO.getSubjectsByClass(cls);
        for (Subject s : subjects) subjectCombo.addItem(s);
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BODY_BOLD);
        l.setForeground(UITheme.TEXT_SECONDARY);
        return l;
    }
}
