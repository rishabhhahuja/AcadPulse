package com.acadpulse.ui;

import com.acadpulse.dao.SubjectDAO;
import com.acadpulse.model.Marks;
import com.acadpulse.model.Student;
import com.acadpulse.model.Subject;
import com.acadpulse.model.User;
import com.acadpulse.service.MarksService;
import com.acadpulse.service.StudentService;
import com.acadpulse.util.UITheme;
import com.acadpulse.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MarksPanel.java - Enter and manage exam marks.
 *
 * FIXES APPLIED:
 *  1. saveMarks() now calls updateMarks() when in edit mode (was always calling addMarks())
 *  2. Delete now uses tracked record IDs (marksIdList) instead of fragile name matching
 *  3. Edit button populates form from tracked record IDs
 */
public class MarksPanel extends JPanel {

    private final MarksService   marksService   = new MarksService();
    private final StudentService studentService = new StudentService();
    private final SubjectDAO     subjectDAO     = new SubjectDAO();
    private final User           loggedInUser;

    // Filter
    private JComboBox<Student> filterStudentCombo;
    private JComboBox<String>  filterClassCombo;

    // Table
    private JTable            marksTable;
    private DefaultTableModel tableModel;

    // FIX: Track actual database IDs for each row in the table
    private final List<Integer> marksIdList = new ArrayList<>();

    // Form fields
    private JComboBox<Student> studentCombo;
    private JComboBox<Subject> subjectCombo;
    private JComboBox<String>  examTypeCombo;
    private JTextField         marksField, totalMarksField, dateField;
    private JLabel             gradePreviewLabel, formTitleLabel;
    private JButton            saveButton, clearButton, deleteButton, editButton;

    // Edit state
    private int editingMarksId = -1;

    public MarksPanel(User user) {
        this.loggedInUser = user;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel title = UITheme.titleLabel("📝  Marks & Grades");
        JLabel sub   = new JLabel("Record student exam results and view grade summaries.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        JPanel titleBar = new JPanel();
        titleBar.setLayout(new BoxLayout(titleBar, BoxLayout.Y_AXIS));
        titleBar.setOpaque(false);
        titleBar.add(title);
        titleBar.add(sub);
        add(titleBar, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildTablePanel(), buildFormPanel());
        split.setDividerLocation(640);
        split.setBorder(new EmptyBorder(16, 0, 0, 0));
        split.setResizeWeight(0.62);
        add(split, BorderLayout.CENTER);
    }

    // ─── Left: Table Panel ────────────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        filterClassCombo = UITheme.styledCombo();
        filterClassCombo.addItem("All Classes");
        studentService.getDistinctClasses().forEach(filterClassCombo::addItem);
        filterClassCombo.setPreferredSize(new Dimension(140, 34));

        filterStudentCombo = new JComboBox<>();
        filterStudentCombo.setFont(UITheme.FONT_BODY);
        filterStudentCombo.setPreferredSize(new Dimension(200, 34));
        filterStudentCombo.addItem(null); // "All Students"

        JButton filterBtn = UITheme.primaryButton("Filter");
        filterBtn.setPreferredSize(new Dimension(90, 34));

        filterBar.add(new JLabel("Class: "));
        filterBar.add(filterClassCombo);
        filterBar.add(new JLabel(" Student: "));
        filterBar.add(filterStudentCombo);
        filterBar.add(filterBtn);

        filterClassCombo.addActionListener(e -> loadStudentsForFilter());
        filterBtn.addActionListener(e -> refreshTable());
        panel.add(filterBar, BorderLayout.NORTH);

        // Table
        String[] cols = {"Student", "Subject", "Exam", "Obtained", "Total", "Percent", "Grade", "Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        marksTable = new JTable(tableModel);
        UITheme.styleTable(marksTable);
        int[] widths = {150, 130, 90, 70, 70, 70, 55, 90};
        for (int i = 0; i < widths.length; i++) {
            marksTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(marksTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        editButton = UITheme.secondaryButton("✏ Edit");
        editButton.addActionListener(e -> editSelectedMark());
        deleteButton = UITheme.dangerButton("🗑 Delete");
        deleteButton.addActionListener(e -> deleteSelectedMark());
        btnRow.add(editButton);
        btnRow.add(deleteButton);
        panel.add(btnRow, BorderLayout.SOUTH);

        refreshTable();
        return panel;
    }

    // ─── Right: Form Panel ────────────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Color.WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        formTitleLabel = new JLabel("➕  Enter Marks");
        formTitleLabel.setFont(UITheme.FONT_HEADING);
        formTitleLabel.setForeground(UITheme.TEXT_PRIMARY);
        formTitleLabel.setBorder(new EmptyBorder(0, 0, 16, 0));
        outer.add(formTitleLabel, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 4, 7, 4);

        int row = 0;

        // Student selector
        studentCombo = new JComboBox<>();
        studentCombo.setFont(UITheme.FONT_BODY);
        loadAllStudentsIntoCombo();
        studentCombo.addActionListener(e -> loadSubjectsForStudent());
        row = addRow(form, gbc, row, "Student *", studentCombo);

        // Subject selector
        subjectCombo = new JComboBox<>();
        subjectCombo.setFont(UITheme.FONT_BODY);
        row = addRow(form, gbc, row, "Subject *", subjectCombo);

        // Exam type
        examTypeCombo = UITheme.styledCombo();
        for (String t : new String[]{"MIDTERM", "FINAL", "ASSIGNMENT", "QUIZ", "PRACTICAL"}) {
            examTypeCombo.addItem(t);
        }
        row = addRow(form, gbc, row, "Exam Type *", examTypeCombo);

        // Marks obtained
        marksField = UITheme.styledField(10);
        marksField.setToolTipText("Marks the student scored");
        row = addRow(form, gbc, row, "Marks Obtained *", marksField);

        // Total marks
        totalMarksField = UITheme.styledField(10);
        totalMarksField.setText("100");
        row = addRow(form, gbc, row, "Total Marks *", totalMarksField);

        // Exam date
        dateField = UITheme.styledField(12);
        dateField.setText(ValidationUtil.today());
        row = addRow(form, gbc, row, "Exam Date", dateField);

        // Grade preview (live)
        gradePreviewLabel = new JLabel(" ");
        gradePreviewLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gradePreviewLabel.setForeground(UITheme.ACCENT);
        row = addRow(form, gbc, row, "Grade Preview", gradePreviewLabel);

        // Live grade calculation
        java.awt.event.KeyAdapter gradeCalc = new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) { updateGradePreview(); }
        };
        marksField.addKeyListener(gradeCalc);
        totalMarksField.addKeyListener(gradeCalc);

        outer.add(new JScrollPane(form) {{ setBorder(null); }}, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnPanel.setBackground(Color.WHITE);
        clearButton = UITheme.secondaryButton("🔄 Clear");
        saveButton  = UITheme.primaryButton("💾 Save");
        saveButton.setPreferredSize(new Dimension(120, 36));
        clearButton.addActionListener(e -> clearForm());
        saveButton.addActionListener(e -> saveMarks());
        btnPanel.add(clearButton);
        btnPanel.add(saveButton);
        outer.add(btnPanel, BorderLayout.SOUTH);

        loadSubjectsForStudent();
        return outer;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private int addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        form.add(UITheme.fieldLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        field.setPreferredSize(new Dimension(200, UITheme.FIELD_HEIGHT));
        form.add(field, gbc);
        return row + 1;
    }

    private void loadAllStudentsIntoCombo() {
        studentCombo.removeAllItems();
        studentService.getAllStudents().forEach(studentCombo::addItem);
    }

    private void loadStudentsForFilter() {
        filterStudentCombo.removeAllItems();
        filterStudentCombo.addItem(null); // "All"
        String cls = (String) filterClassCombo.getSelectedItem();
        if (cls != null && !"All Classes".equals(cls)) {
            studentService.getStudentsByClass(cls).forEach(filterStudentCombo::addItem);
        } else {
            studentService.getAllStudents().forEach(filterStudentCombo::addItem);
        }
    }

    private void loadSubjectsForStudent() {
        subjectCombo.removeAllItems();
        Student s = (Student) studentCombo.getSelectedItem();
        if (s != null) {
            subjectDAO.getSubjectsByClass(s.getClassName()).forEach(subjectCombo::addItem);
        }
    }

    private void updateGradePreview() {
        try {
            double obtained = Double.parseDouble(marksField.getText().trim());
            double total    = Double.parseDouble(totalMarksField.getText().trim());
            if (total > 0) {
                double pct = (obtained / total) * 100;
                Marks temp = new Marks(); temp.setMarksObtained(obtained); temp.setTotalMarks(total);
                gradePreviewLabel.setText(String.format("%.1f%%  →  %s", pct, temp.getGrade()));
                gradePreviewLabel.setForeground(obtained >= total * 0.5 ? UITheme.SUCCESS : UITheme.DANGER);
            }
        } catch (NumberFormatException e) {
            gradePreviewLabel.setText(" ");
        }
    }

    /**
     * Refreshes the marks table. FIX: Now tracks actual record IDs in marksIdList.
     */
    public void refreshTable() {
        tableModel.setRowCount(0);
        marksIdList.clear(); // FIX: Clear tracked IDs

        List<Marks> allMarks;

        Student selectedStudent = (Student) filterStudentCombo.getSelectedItem();
        if (selectedStudent != null) {
            allMarks = marksService.getMarksByStudent(selectedStudent.getId());
        } else {
            allMarks = marksService.getAllMarks();
        }

        for (Marks m : allMarks) {
            marksIdList.add(m.getId()); // FIX: Store the DB ID for this row
            tableModel.addRow(new Object[]{
                m.getStudentName(),
                m.getSubjectName(),
                m.getExamType(),
                m.getMarksObtained(),
                m.getTotalMarks(),
                String.format("%.1f%%", m.getPercentage()),
                m.getGrade(),
                m.getExamDate()
            });
        }
    }

    /**
     * FIX: saveMarks() now correctly calls updateMarks() when editing,
     * and addMarks() only when creating a new record.
     */
    private void saveMarks() {
        Student student = (Student) studentCombo.getSelectedItem();
        Subject subject = (Subject) subjectCombo.getSelectedItem();

        if (student == null || subject == null) {
            JOptionPane.showMessageDialog(this, "Select student and subject.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double obtained = Double.parseDouble(marksField.getText().trim());
            double total    = Double.parseDouble(totalMarksField.getText().trim());
            String examType = (String) examTypeCombo.getSelectedItem();
            String date     = dateField.getText().trim();

            Marks marks = new Marks(student.getId(), subject.getId(), examType, obtained, total);
            marks.setExamDate(date.isEmpty() ? ValidationUtil.today() : date);

            String err;
            if (editingMarksId > 0) {
                // FIX: In edit mode, call updateMarks() instead of addMarks()
                marks.setId(editingMarksId);
                err = marksService.updateMarks(marks);
            } else {
                // New record: call addMarks()
                err = marksService.addMarks(marks);
            }

            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.WARNING_MESSAGE);
            } else {
                String msg = editingMarksId > 0 ? "✅ Marks updated!" : "✅ Marks saved!";
                JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Marks must be numeric values.", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * FIX: Edit now loads the selected record using the tracked ID list,
     * and populates the form fields for editing.
     */
    private void editSelectedMark() {
        int row = marksTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a record to edit.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // FIX: Get the actual database ID from our tracked list
        int marksId = marksIdList.get(row);

        // Find the full Marks object by scanning (we already have data in the table)
        List<Marks> allMarks;
        Student selectedStudent = (Student) filterStudentCombo.getSelectedItem();
        if (selectedStudent != null) {
            allMarks = marksService.getMarksByStudent(selectedStudent.getId());
        } else {
            allMarks = marksService.getAllMarks();
        }

        Marks target = null;
        for (Marks m : allMarks) {
            if (m.getId() == marksId) {
                target = m;
                break;
            }
        }

        if (target != null) {
            editingMarksId = target.getId();
            marksField.setText(String.valueOf(target.getMarksObtained()));
            totalMarksField.setText(String.valueOf(target.getTotalMarks()));
            dateField.setText(target.getExamDate() != null ? target.getExamDate() : "");

            // Set exam type
            for (int i = 0; i < examTypeCombo.getItemCount(); i++) {
                if (examTypeCombo.getItemAt(i).equals(target.getExamType())) {
                    examTypeCombo.setSelectedIndex(i);
                    break;
                }
            }

            formTitleLabel.setText("✏  Edit Marks (ID: " + marksId + ")");
            saveButton.setText("💾 Update");
            updateGradePreview();
        }
    }

    /**
     * FIX: Delete now uses the tracked record ID directly — no fragile name matching.
     */
    private void deleteSelectedMark() {
        int row = marksTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a record to delete.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // FIX: Get the actual database ID from our tracked list
        int marksId = marksIdList.get(row);

        String studentName = (String) tableModel.getValueAt(row, 0);
        String subjectName = (String) tableModel.getValueAt(row, 1);
        String examType    = (String) tableModel.getValueAt(row, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this marks record?\n\n" +
            "Student: " + studentName + "\n" +
            "Subject: " + subjectName + "\n" +
            "Exam: " + examType,
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (marksService.deleteMarks(marksId)) {
                JOptionPane.showMessageDialog(this, "✅ Record deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed to delete record.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        editingMarksId = -1;
        marksField.setText("");
        totalMarksField.setText("100");
        dateField.setText(ValidationUtil.today());
        gradePreviewLabel.setText(" ");
        examTypeCombo.setSelectedIndex(0);
        formTitleLabel.setText("➕  Enter Marks");
        saveButton.setText("💾 Save");
    }
}
