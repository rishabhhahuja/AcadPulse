package com.acadpulse.ui;

import com.acadpulse.model.Student;
import com.acadpulse.service.StudentService;
import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * StudentPanel.java - Student Management screen.
 *
 * FEATURES:
 *  - Table showing all students with search/filter
 *  - Add student form (right side)
 *  - Edit selected student
 *  - Delete student with confirmation
 *
 * LAYOUT:
 *  ┌───────────────────────┬──────────────────────────┐
 *  │  Search Bar + Filter  │                          │
 *  ├───────────────────────┤    ADD / EDIT FORM       │
 *  │                       │                          │
 *  │   STUDENT TABLE       │  Name, Class, Section,   │
 *  │                       │  Email, Phone, Gender,   │
 *  │   (scrollable)        │  Address                 │
 *  │                       │                          │
 *  │   [Edit] [Delete]     │  [Save]  [Clear]         │
 *  └───────────────────────┴──────────────────────────┘
 */
public class StudentPanel extends JPanel {

    private final StudentService studentService = new StudentService();

    // Table components
    private JTable          studentTable;
    private DefaultTableModel tableModel;
    private JTextField      searchField;
    private JComboBox<String> classFilterCombo;

    // Form fields
    private JTextField  nameField, emailField, phoneField, addressField;
    private JComboBox<String> classNameCombo, sectionCombo, genderCombo;
    private JLabel      formTitle;
    private JButton     saveButton, clearButton, deleteButton, editButton;

    // State: which student is being edited (-1 = adding new)
    private int editingStudentId = -1;

    public StudentPanel() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 20, 24));
        buildUI();
    }

    private void buildUI() {
        // ─── Page Title ─────────────────────────────────────────────────────
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        JLabel title = UITheme.titleLabel("👥  Student Management");
        JLabel subtitle = new JLabel("Register, edit, and manage student records.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_SECONDARY);
        JPanel titleText = new JPanel();
        titleText.setLayout(new BoxLayout(titleText, BoxLayout.Y_AXIS));
        titleText.setOpaque(false);
        titleText.add(title);
        titleText.add(Box.createVerticalStrut(2));
        titleText.add(subtitle);
        titleBar.add(titleText, BorderLayout.WEST);
        add(titleBar, BorderLayout.NORTH);

        // ─── Main Split Pane ─────────────────────────────────────────────────
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            buildTablePanel(), buildFormPanel());
        splitPane.setDividerLocation(640);
        splitPane.setBorder(null);
        splitPane.setResizeWeight(0.62);
        splitPane.setOpaque(false);
        splitPane.setBorder(new EmptyBorder(16, 0, 0, 0));
        add(splitPane, BorderLayout.CENTER);
    }

    // ─── LEFT SIDE: Table Panel ───────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));

        // ─ Search & Filter bar ───────────────────────────────────────────────
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        searchField = UITheme.styledField(18);
        searchField.setToolTipText("Search by name, ID, email...");
        JButton searchBtn = UITheme.primaryButton("🔍 Search");
        searchBtn.setPreferredSize(new Dimension(110, 34));

        classFilterCombo = UITheme.styledCombo();
        classFilterCombo.addItem("All Classes");
        loadClassFilter();
        classFilterCombo.setPreferredSize(new Dimension(150, 34));
        classFilterCombo.setToolTipText("Filter by class");

        JButton clearFilterBtn = UITheme.secondaryButton("Clear");
        clearFilterBtn.setPreferredSize(new Dimension(80, 34));

        filterBar.add(new JLabel("🔍 "));
        filterBar.add(searchField);
        filterBar.add(searchBtn);
        filterBar.add(new JLabel("  Class: "));
        filterBar.add(classFilterCombo);
        filterBar.add(clearFilterBtn);

        panel.add(filterBar, BorderLayout.NORTH);

        // ─ Table ─────────────────────────────────────────────────────────────
        String[] columns = {"ID", "Name", "Class", "Section", "Gender", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        studentTable = new JTable(tableModel);
        UITheme.styleTable(studentTable);

        // Set column widths
        int[] widths = {70, 180, 90, 65, 70, 180, 110};
        for (int i = 0; i < widths.length; i++) {
            studentTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true));
        panel.add(scrollPane, BorderLayout.CENTER);

        // ─ Action buttons below table ─────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);

        editButton   = UITheme.secondaryButton("✏ Edit");
        deleteButton = UITheme.dangerButton("🗑 Delete");
        JLabel countLabel = new JLabel();
        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(UITheme.TEXT_SECONDARY);

        btnRow.add(editButton);
        btnRow.add(deleteButton);
        btnRow.add(Box.createHorizontalStrut(20));
        btnRow.add(countLabel);

        panel.add(btnRow, BorderLayout.SOUTH);

        // ─ Wire up actions ────────────────────────────────────────────────
        searchBtn.addActionListener(e -> refreshTable());
        searchField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) refreshTable();
            }
        });
        classFilterCombo.addActionListener(e -> refreshTable());
        clearFilterBtn.addActionListener(e -> {
            searchField.setText("");
            classFilterCombo.setSelectedIndex(0);
            refreshTable();
        });
        editButton.addActionListener(e -> editSelectedStudent());
        deleteButton.addActionListener(e -> deleteSelectedStudent());

        // Update count after refresh
        tableModel.addTableModelListener(e -> {
            countLabel.setText(tableModel.getRowCount() + " student(s)");
        });

        refreshTable();
        return panel;
    }

    // ─── RIGHT SIDE: Form Panel ───────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Color.WHITE);
        outer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        formTitle = new JLabel("➕  Add New Student");
        formTitle.setFont(UITheme.FONT_HEADING);
        formTitle.setForeground(UITheme.TEXT_PRIMARY);
        formTitle.setBorder(new EmptyBorder(0, 0, 16, 0));
        outer.add(formTitle, BorderLayout.NORTH);

        // Form grid: 2 columns (label, field)
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        // Helper to add a row
        int row = 0;

        // Name (required)
        nameField = UITheme.styledField(20);
        row = addFormRow(form, gbc, row, "Full Name *", nameField);

        // Class (required)
        classNameCombo = UITheme.styledCombo();
        String[] classes = {"Class 9", "Class 10", "Class 11", "Class 12"};
        for (String c : classes) classNameCombo.addItem(c);
        row = addFormRow(form, gbc, row, "Class *", classNameCombo);

        // Section (required)
        sectionCombo = UITheme.styledCombo();
        for (String s : new String[]{"A", "B", "C", "D", "E"}) sectionCombo.addItem(s);
        row = addFormRow(form, gbc, row, "Section *", sectionCombo);

        // Gender
        genderCombo = UITheme.styledCombo();
        for (String g : new String[]{"Male", "Female", "Other"}) genderCombo.addItem(g);
        row = addFormRow(form, gbc, row, "Gender", genderCombo);

        // Email
        emailField = UITheme.styledField(20);
        row = addFormRow(form, gbc, row, "Email", emailField);

        // Phone
        phoneField = UITheme.styledField(20);
        row = addFormRow(form, gbc, row, "Phone", phoneField);

        // Address
        addressField = UITheme.styledField(20);
        row = addFormRow(form, gbc, row, "Address", addressField);

        // Required fields note
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        JLabel noteLabel = new JLabel("* Required fields");
        noteLabel.setFont(UITheme.FONT_SMALL);
        noteLabel.setForeground(UITheme.TEXT_SECONDARY);
        form.add(noteLabel, gbc);
        gbc.gridwidth = 1;

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        outer.add(formScroll, BorderLayout.CENTER);

        // ─ Save / Clear buttons ────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        btnPanel.setBackground(Color.WHITE);
        clearButton = UITheme.secondaryButton("🔄 Clear");
        saveButton  = UITheme.primaryButton("💾 Save");
        saveButton.setPreferredSize(new Dimension(120, 36));
        btnPanel.add(clearButton);
        btnPanel.add(saveButton);
        outer.add(btnPanel, BorderLayout.SOUTH);

        // Wire up buttons
        saveButton.addActionListener(e -> saveStudent());
        clearButton.addActionListener(e -> clearForm());

        return outer;
    }

    /** Helper to add label + field row to form using GridBagLayout */
    private int addFormRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel label = UITheme.fieldLabel(labelText);
        form.add(label, gbc);

        gbc.gridx = 1; gbc.weightx = 0.65;
        field.setPreferredSize(new Dimension(220, UITheme.FIELD_HEIGHT));
        form.add(field, gbc);
        return row + 1;
    }

    // ─── ACTIONS ──────────────────────────────────────────────────────────────

    /**
     * Refreshes the student table from the database.
     * Applies search text and class filter if set.
     */
    public void refreshTable() {
        tableModel.setRowCount(0); // Clear existing rows

        List<Student> students;
        String search    = searchField.getText().trim();
        String classFilter = (String) classFilterCombo.getSelectedItem();

        if (!search.isEmpty()) {
            students = studentService.searchStudents(search);
        } else if (!"All Classes".equals(classFilter)) {
            students = studentService.getStudentsByClass(classFilter);
        } else {
            students = studentService.getAllStudents();
        }

        for (Student s : students) {
            tableModel.addRow(new Object[]{
                s.getStudentId(),
                s.getName(),
                s.getClassName(),
                s.getSection(),
                s.getGender(),
                s.getEmail(),
                s.getPhone()
            });
        }

        loadClassFilter(); // Refresh filter dropdown
    }

    /**
     * Saves or updates a student based on form state.
     * Shows validation errors if fields are invalid.
     */
    private void saveStudent() {
        Student student = new Student();
        student.setName(nameField.getText().trim());
        student.setClassName((String) classNameCombo.getSelectedItem());
        student.setSection((String) sectionCombo.getSelectedItem());
        student.setGender((String) genderCombo.getSelectedItem());
        student.setEmail(emailField.getText().trim());
        student.setPhone(phoneField.getText().trim());
        student.setAddress(addressField.getText().trim());

        String error;
        if (editingStudentId > 0) {
            // Editing existing student
            student.setId(editingStudentId);
            error = studentService.updateStudent(student);
        } else {
            // Adding new student
            error = studentService.addStudent(student);
        }

        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.WARNING_MESSAGE);
        } else {
            String msg = editingStudentId > 0
                ? "Student updated successfully!"
                : "Student '" + student.getName() + "' added with ID: " + student.getStudentId() + "!";
            JOptionPane.showMessageDialog(this, "✅ " + msg, "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            refreshTable();
        }
    }

    /**
     * Loads the selected student's data into the form for editing.
     */
    private void editSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a student from the table first.",
                "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String studentId = (String) tableModel.getValueAt(row, 0);

        // Find student by student_id code
        List<Student> students = studentService.getAllStudents();
        Student s = students.stream()
            .filter(st -> st.getStudentId().equals(studentId))
            .findFirst().orElse(null);

        if (s != null) {
            editingStudentId = s.getId();
            nameField.setText(s.getName());
            setComboItem(classNameCombo, s.getClassName());
            setComboItem(sectionCombo,   s.getSection());
            setComboItem(genderCombo,    s.getGender());
            emailField.setText(s.getEmail()   != null ? s.getEmail()   : "");
            phoneField.setText(s.getPhone()   != null ? s.getPhone()   : "");
            addressField.setText(s.getAddress() != null ? s.getAddress() : "");

            formTitle.setText("✏  Edit Student: " + s.getName());
            saveButton.setText("💾 Update");
        }
    }

    /** Deletes the selected student after confirmation. */
    private void deleteSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a student to delete.",
                "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String name      = (String) tableModel.getValueAt(row, 1);
        String studentId = (String) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
            "⚠ Are you sure you want to delete student:\n" +
            "Name: " + name + "\nID: " + studentId + "\n\n" +
            "This will also delete all their attendance and marks records!",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            List<Student> students = studentService.getAllStudents();
            Student s = students.stream()
                .filter(st -> st.getStudentId().equals(studentId))
                .findFirst().orElse(null);
            if (s != null) {
                String err = studentService.deleteStudent(s.getId());
                if (err == null) {
                    JOptionPane.showMessageDialog(this, "✅ Student deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                    clearForm();
                } else {
                    JOptionPane.showMessageDialog(this, "Error: " + err, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    /** Clears the form and resets to "Add New" mode. */
    private void clearForm() {
        editingStudentId = -1;
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");
        classNameCombo.setSelectedIndex(0);
        sectionCombo.setSelectedIndex(0);
        genderCombo.setSelectedIndex(0);
        formTitle.setText("➕  Add New Student");
        saveButton.setText("💾 Save");
    }

    /** Loads class names from DB into the filter dropdown. */
    private void loadClassFilter() {
        String current = (String) classFilterCombo.getSelectedItem();
        classFilterCombo.removeAllItems();
        classFilterCombo.addItem("All Classes");
        for (String c : studentService.getDistinctClasses()) {
            classFilterCombo.addItem(c);
        }
        if (current != null) {
            for (int i = 0; i < classFilterCombo.getItemCount(); i++) {
                if (classFilterCombo.getItemAt(i).equals(current)) {
                    classFilterCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    /** Selects an item in a JComboBox matching the given value. */
    private void setComboItem(JComboBox<String> combo, String value) {
        if (value == null) return;
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).equalsIgnoreCase(value)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}
