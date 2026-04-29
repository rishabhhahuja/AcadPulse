package com.acadpulse.ui;

import com.acadpulse.model.User;
import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * MainFrame.java - Master application window after login.
 *
 * Role-based navigation:
 *  ADMIN   — Dashboard, Students, Attendance, Marks, Analytics, Reports
 *  TEACHER — Dashboard, Attendance, Marks, Analytics, Reports
 *  STUDENT — My Portal (personal self-service view only)
 */
public class MainFrame extends JFrame {

    private final User      loggedInUser;
    private JPanel          contentArea;
    private CardLayout      cardLayout;
    private JLabel          currentPageLabel;
    private JButton         activeSidebarBtn = null;

    // Panels (created once, reused)
    private DashboardPanel     dashboardPanel;
    private StudentPanel       studentPanel;
    private AttendancePanel    attendancePanel;
    private MarksPanel         marksPanel;
    private AnalyticsPanel     analyticsPanel;
    private ReportPanel        reportPanel;
    private StudentPortalPanel studentPortalPanel;

    public MainFrame(User user) {
        this.loggedInUser = user;
        initUI();
        // Show the appropriate default panel based on role
        if (user.isStudent()) {
            showPanel("STUDENT_PORTAL");
        } else {
            showPanel("DASHBOARD");
        }
    }

    private void initUI() {
        setTitle("AcadPulse — " + loggedInUser.getFullName());
        setSize(1280, 760);
        setMinimumSize(new Dimension(1050, 640));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { confirmAndExit(); }
        });

        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
    }

    // ─── TOP BAR ─────────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.SURFACE);
        topBar.setPreferredSize(new Dimension(0, UITheme.TOPBAR_HEIGHT));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
            new EmptyBorder(0, 22, 0, 22)
        ));

        // Left: current page name
        currentPageLabel = new JLabel("Dashboard");
        currentPageLabel.setFont(UITheme.FONT_HEADING);
        currentPageLabel.setForeground(UITheme.TEXT_PRIMARY);

        // Right: user pill + logout
        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightSide.setBackground(UITheme.SURFACE);

        // Role badge chip
        Color roleColor = UITheme.getRoleColor(loggedInUser.getRole());
        Color roleLightBg = UITheme.getRoleLightColor(loggedInUser.getRole());

        JLabel roleBadge = new JLabel(loggedInUser.getRoleLabel());
        roleBadge.setFont(UITheme.FONT_SMALL_BOLD);
        roleBadge.setForeground(roleColor);
        roleBadge.setBackground(roleLightBg);
        roleBadge.setOpaque(true);
        roleBadge.setBorder(new EmptyBorder(3, 10, 3, 10));

        // User name
        JLabel userNameLbl = new JLabel(loggedInUser.getFullName());
        userNameLbl.setFont(UITheme.FONT_BODY_BOLD);
        userNameLbl.setForeground(UITheme.TEXT_PRIMARY);

        // User pill container
        JPanel userPill = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        userPill.setBackground(UITheme.PRIMARY_BG);
        userPill.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(5, 14, 5, 14)
        ));
        userPill.add(new JLabel("●") {{
            setFont(UITheme.FONT_SMALL);
            setForeground(roleColor);
        }});
        userPill.add(userNameLbl);
        userPill.add(roleBadge);

        // Logout button
        JButton logoutBtn = new JButton("Sign Out");
        logoutBtn.setFont(UITheme.FONT_BUTTON);
        logoutBtn.setBackground(UITheme.DANGER_BG);
        logoutBtn.setForeground(UITheme.DANGER);
        logoutBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(252, 165, 165), 1, true),
            new EmptyBorder(5, 14, 5, 14)
        ));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setOpaque(true);
        logoutBtn.addActionListener(e -> confirmAndExit());

        rightSide.add(userPill);
        rightSide.add(logoutBtn);

        topBar.add(currentPageLabel, BorderLayout.CENTER);
        topBar.add(rightSide,         BorderLayout.EAST);
        return topBar;
    }

    // ─── SIDEBAR ─────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Logo
        JPanel logoArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoArea.setBackground(UITheme.SIDEBAR_BG);
        logoArea.setBorder(new EmptyBorder(20, 22, 14, 22));
        JLabel logoText = new JLabel("AcadPulse");
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoText.setForeground(Color.WHITE);
        logoArea.add(logoText);
        sidebar.add(logoArea);

        // User role indicator
        JPanel roleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleRow.setBackground(UITheme.SIDEBAR_BG);
        roleRow.setBorder(new EmptyBorder(0, 22, 16, 22));
        Color roleColor = UITheme.getRoleColor(loggedInUser.getRole());
        JLabel roleInd = new JLabel("●  " + loggedInUser.getRoleLabel() + " Access");
        roleInd.setFont(UITheme.FONT_SMALL);
        roleInd.setForeground(roleColor);
        roleRow.add(roleInd);
        sidebar.add(roleRow);

        sidebar.add(buildSidebarDivider());
        sidebar.add(Box.createVerticalStrut(6));

        // ─── Navigation items (role-based) ───────────────────────────────────
        if (loggedInUser.isStudent()) {
            buildStudentNav(sidebar);
        } else if (loggedInUser.isTeacher()) {
            buildTeacherNav(sidebar);
        } else {
            buildAdminNav(sidebar);
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(buildSidebarDivider());

        // Version footer
        JLabel versionLbl = new JLabel("v2.0  •  AcadPulse");
        versionLbl.setFont(UITheme.FONT_SMALL);
        versionLbl.setForeground(new Color(55, 70, 95));
        versionLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        versionLbl.setBorder(new EmptyBorder(10, 0, 14, 0));
        sidebar.add(versionLbl);

        return sidebar;
    }

    private void buildAdminNav(JPanel sidebar) {
        addNavSection(sidebar, "OVERVIEW");
        addNavBtn(sidebar, "Dashboard",   "DASHBOARD",      "Dashboard Overview");
        addNavSection(sidebar, "MANAGEMENT");
        addNavBtn(sidebar, "Students",    "STUDENTS",       "Student Management");
        addNavBtn(sidebar, "Attendance",  "ATTENDANCE",     "Attendance Management");
        addNavBtn(sidebar, "Marks",       "MARKS",          "Marks & Grades");
        addNavSection(sidebar, "INSIGHTS");
        addNavBtn(sidebar, "Analytics",   "ANALYTICS",      "Performance Analytics");
        addNavBtn(sidebar, "Reports",     "REPORTS",        "Generate Reports");
    }

    private void buildTeacherNav(JPanel sidebar) {
        addNavSection(sidebar, "OVERVIEW");
        addNavBtn(sidebar, "Dashboard",   "DASHBOARD",      "Dashboard Overview");
        addNavSection(sidebar, "CLASSROOM");
        addNavBtn(sidebar, "Attendance",  "ATTENDANCE",     "Mark Attendance");
        addNavBtn(sidebar, "Marks",       "MARKS",          "Record Marks");
        addNavSection(sidebar, "INSIGHTS");
        addNavBtn(sidebar, "Analytics",   "ANALYTICS",      "Class Analytics");
        addNavBtn(sidebar, "Reports",     "REPORTS",        "Generate Reports");
    }

    private void buildStudentNav(JPanel sidebar) {
        addNavSection(sidebar, "MY PORTAL");
        addNavBtn(sidebar, "My Overview",   "STUDENT_PORTAL", "My Academic Overview");
    }

    private void addNavSection(JPanel sidebar, String label) {
        JLabel sectionLbl = new JLabel(label);
        sectionLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        sectionLbl.setForeground(new Color(55, 70, 95));
        sectionLbl.setBorder(new EmptyBorder(12, 22, 4, 22));
        sectionLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sectionLbl);
    }

    private void addNavBtn(JPanel sidebar, String label, String panelName, String pageTitle) {
        JButton btn = new JButton(label);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.SIDEBAR_TEXT);
        btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(9, 22, 9, 22));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != activeSidebarBtn) {
                    btn.setBackground(UITheme.SIDEBAR_HOVER);
                    btn.setForeground(Color.WHITE);
                }
            }
            public void mouseExited(MouseEvent e) {
                if (btn != activeSidebarBtn) {
                    btn.setBackground(UITheme.SIDEBAR_BG);
                    btn.setForeground(UITheme.SIDEBAR_TEXT);
                }
            }
        });

        btn.addActionListener(e -> {
            setActiveSidebarButton(btn);
            currentPageLabel.setText(pageTitle);
            showPanel(panelName);
        });

        sidebar.add(btn);
    }

    private void setActiveSidebarButton(JButton btn) {
        if (activeSidebarBtn != null) {
            activeSidebarBtn.setBackground(UITheme.SIDEBAR_BG);
            activeSidebarBtn.setForeground(UITheme.SIDEBAR_TEXT);
        }
        activeSidebarBtn = btn;
        btn.setBackground(UITheme.SIDEBAR_ACTIVE_BG);
        btn.setForeground(Color.WHITE);
    }

    private JPanel buildSidebarDivider() {
        JPanel div = new JPanel();
        div.setBackground(new Color(25, 38, 60));
        div.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 1));
        return div;
    }

    // ─── CONTENT AREA ─────────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.PRIMARY_BG);

        // Always create dashboard + core panels
        dashboardPanel  = new DashboardPanel(loggedInUser, this);
        contentArea.add(dashboardPanel, "DASHBOARD");

        if (loggedInUser.isAdmin() || loggedInUser.isTeacher()) {
            attendancePanel = new AttendancePanel(loggedInUser);
            marksPanel      = new MarksPanel(loggedInUser);
            analyticsPanel  = new AnalyticsPanel();
            reportPanel     = new ReportPanel(loggedInUser);
            contentArea.add(attendancePanel, "ATTENDANCE");
            contentArea.add(marksPanel,      "MARKS");
            contentArea.add(analyticsPanel,  "ANALYTICS");
            contentArea.add(reportPanel,     "REPORTS");
        }

        if (loggedInUser.isAdmin()) {
            studentPanel = new StudentPanel();
            contentArea.add(studentPanel, "STUDENTS");
        }

        if (loggedInUser.isStudent()) {
            studentPortalPanel = new StudentPortalPanel(loggedInUser);
            contentArea.add(studentPortalPanel, "STUDENT_PORTAL");
        }

        return contentArea;
    }

    /** Switches visible panel and refreshes its data. */
    public void showPanel(String panelName) {
        cardLayout.show(contentArea, panelName);
        switch (panelName) {
            case "DASHBOARD"      -> dashboardPanel.refreshStats();
            case "STUDENTS"       -> { if (studentPanel    != null) studentPanel.refreshTable(); }
            case "ANALYTICS"      -> { if (analyticsPanel  != null) analyticsPanel.refreshStudentList(); }
            case "REPORTS"        -> { if (reportPanel     != null) reportPanel.refreshStudentList(); }
            case "STUDENT_PORTAL" -> { if (studentPortalPanel != null) studentPortalPanel.refresh(); }
        }
    }

    // ─── EXIT ─────────────────────────────────────────────────────────────────

    private void confirmAndExit() {
        int choice = JOptionPane.showConfirmDialog(
            this, "Sign out and close AcadPulse?", "Sign Out",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            com.acadpulse.db.DBConnection.closeConnection();
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionScreen().setVisible(true));
        }
    }
}
