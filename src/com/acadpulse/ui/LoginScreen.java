package com.acadpulse.ui;

import com.acadpulse.model.User;
import com.acadpulse.service.AuthService;
import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginScreen.java - Role-specific authentication screen.
 *
 * Accepts a role string ("ADMIN", "TEACHER", "STUDENT") and renders
 * a tailored login form: different colors, labels, hints, and icon per role.
 *
 * Layout:
 *  Left half  — dark sidebar with role branding, features list
 *  Right half — white login form (username/password + sign-in button)
 */
public class LoginScreen extends JFrame {

    private final String role;
    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton;
    private JLabel         statusLabel;
    private JCheckBox      showPasswordCheck;

    private final AuthService authService = new AuthService();

    public LoginScreen(String role) {
        this.role = (role == null) ? "TEACHER" : role.toUpperCase();
        initUI();
    }

    // ─── UI CONSTRUCTION ─────────────────────────────────────────────────────

    private void initUI() {
        Color roleColor = UITheme.getRoleColor(role);

        setTitle("AcadPulse — " + getRoleTitle());
        setSize(900, 560);
        setMinimumSize(new Dimension(780, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        add(buildLeftPanel(roleColor));
        add(buildRightPanel(roleColor));

        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
    }

    // ─── LEFT PANEL (branding) ────────────────────────────────────────────────

    private JPanel buildLeftPanel(Color roleColor) {
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(UITheme.SIDEBAR_BG);

        JPanel content = new JPanel();
        content.setBackground(UITheme.SIDEBAR_BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(0, 44, 0, 44));

        // Role pill badge
        JLabel rolePill = new JLabel("  " + getRoleBadge() + "  ");
        rolePill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        rolePill.setForeground(roleColor);
        rolePill.setBackground(new Color(
            Math.max(0, roleColor.getRed()   / 5),
            Math.max(0, roleColor.getGreen() / 5),
            Math.max(0, roleColor.getBlue()  / 5)
        ));
        rolePill.setOpaque(true);
        rolePill.setBorder(new EmptyBorder(5, 0, 5, 0));
        rolePill.setAlignmentX(Component.LEFT_ALIGNMENT);

        // App name
        JLabel appName = new JLabel("AcadPulse");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 28));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Role-specific subtitle
        JLabel roleSubtitle = new JLabel(getRoleTitle());
        roleSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        roleSubtitle.setForeground(roleColor);
        roleSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Thin accent divider
        JPanel divider = new JPanel();
        divider.setBackground(new Color(38, 55, 90));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Features list
        JPanel features = new JPanel();
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        features.setOpaque(false);
        features.setAlignmentX(Component.LEFT_ALIGNMENT);
        features.setBorder(new EmptyBorder(20, 0, 0, 0));
        for (String f : getRoleFeatures()) {
            JLabel fl = new JLabel("  ✓  " + f);
            fl.setFont(UITheme.FONT_BODY);
            fl.setForeground(UITheme.SIDEBAR_TEXT);
            fl.setBorder(new EmptyBorder(5, 0, 5, 0));
            features.add(fl);
        }

        content.add(rolePill);
        content.add(Box.createVerticalStrut(20));
        content.add(appName);
        content.add(Box.createVerticalStrut(4));
        content.add(roleSubtitle);
        content.add(Box.createVerticalStrut(24));
        content.add(divider);
        content.add(features);

        left.add(content);
        return left;
    }

    // ─── RIGHT PANEL (form) ───────────────────────────────────────────────────

    private JPanel buildRightPanel(Color roleColor) {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UITheme.SURFACE);

        JPanel form = new JPanel();
        form.setBackground(UITheme.SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(16, 52, 24, 52));

        // Back link
        JLabel backLink = new JLabel("← Back to Role Selection");
        backLink.setFont(UITheme.FONT_SMALL);
        backLink.setForeground(UITheme.TEXT_MUTED);
        backLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        backLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { goBack(); }
            public void mouseEntered(MouseEvent e) { backLink.setForeground(roleColor); }
            public void mouseExited(MouseEvent e)  { backLink.setForeground(UITheme.TEXT_MUTED); }
        });

        // Heading
        JLabel heading = new JLabel("Welcome back");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(UITheme.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subheading = new JLabel(getRoleSubheading());
        subheading.setFont(UITheme.FONT_BODY);
        subheading.setForeground(UITheme.TEXT_SECONDARY);
        subheading.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(backLink);
        form.add(Box.createVerticalStrut(18));
        form.add(heading);
        form.add(Box.createVerticalStrut(4));
        form.add(subheading);
        form.add(Box.createVerticalStrut(28));

        // Username field
        String userLabel = getUsernameLabel();
        JLabel uLabel = new JLabel(userLabel);
        uLabel.setFont(UITheme.FONT_BODY_BOLD);
        uLabel.setForeground(UITheme.TEXT_PRIMARY);
        uLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setFont(UITheme.FONT_BODY);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleBorderedField(usernameField, roleColor);

        form.add(uLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));

        // Password field
        JLabel pLabel = new JLabel("Password");
        pLabel.setFont(UITheme.FONT_BODY_BOLD);
        pLabel.setForeground(UITheme.TEXT_PRIMARY);
        pLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(UITheme.FONT_BODY);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleBorderedField(passwordField, roleColor);

        showPasswordCheck = new JCheckBox("Show password");
        showPasswordCheck.setFont(UITheme.FONT_SMALL);
        showPasswordCheck.setBackground(UITheme.SURFACE);
        showPasswordCheck.setForeground(UITheme.TEXT_SECONDARY);
        showPasswordCheck.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPasswordCheck.addActionListener(e ->
            passwordField.setEchoChar(showPasswordCheck.isSelected() ? (char) 0 : '•')
        );

        form.add(pLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(6));
        form.add(showPasswordCheck);
        form.add(Box.createVerticalStrut(20));

        // Sign-in button
        loginButton = new JButton("Sign In");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(roleColor);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setOpaque(true);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        Color darkRole = UITheme.getRoleDarkColor(role);
        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { loginButton.setBackground(darkRole); }
            public void mouseExited(MouseEvent e)  { loginButton.setBackground(roleColor); }
        });
        loginButton.addActionListener(e -> attemptLogin());

        form.add(loginButton);
        form.add(Box.createVerticalStrut(10));

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(16));

        // Demo hint box
        JPanel hint = buildHintBox(roleColor);
        form.add(hint);

        right.add(form);

        // Enter key triggers login
        KeyAdapter enter = new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) attemptLogin();
            }
        };
        usernameField.addKeyListener(enter);
        passwordField.addKeyListener(enter);

        return right;
    }

    private JPanel buildHintBox(Color roleColor) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(UITheme.PRIMARY_BG);
        box.setBorder(new CompoundBorder(
            new LineBorder(UITheme.BORDER, 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JLabel hint = new JLabel("<html><b>Demo credentials:</b><br/>" + getDemoHint() + "</html>");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        box.add(hint, BorderLayout.CENTER);
        return box;
    }

    // ─── LOGIN LOGIC ──────────────────────────────────────────────────────────

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty()) { showError("Please enter your " + getUsernameLabel().toLowerCase() + "."); return; }
        if (password.isEmpty()) { showError("Please enter your password."); return; }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");
        statusLabel.setText(" ");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return authService.login(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        // Verify role matches selected portal
                        if (!user.getRole().equalsIgnoreCase(role)) {
                            showError("This account doesn't have " + getRoleTitle() + " access.");
                            loginButton.setText("Sign In");
                            loginButton.setBackground(UITheme.getRoleColor(role));
                            loginButton.setEnabled(true);
                            passwordField.setText("");
                            shakeWindow();
                            return;
                        }
                        loginButton.setText("✓  Welcome!");
                        loginButton.setBackground(UITheme.SUCCESS);
                        Timer t = new Timer(350, ev -> {
                            dispose();
                            SwingUtilities.invokeLater(() -> new MainFrame(user).setVisible(true));
                        });
                        t.setRepeats(false);
                        t.start();
                    } else {
                        showError("Invalid credentials. Please try again.");
                        passwordField.setText("");
                        loginButton.setText("Sign In");
                        loginButton.setBackground(UITheme.getRoleColor(role));
                        loginButton.setEnabled(true);
                        passwordField.requestFocusInWindow();
                        shakeWindow();
                    }
                } catch (Exception ex) {
                    showError("Error: " + ex.getMessage());
                    loginButton.setText("Sign In");
                    loginButton.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void goBack() {
        dispose();
        SwingUtilities.invokeLater(() -> new RoleSelectionScreen().setVisible(true));
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(UITheme.DANGER);
    }

    private void shakeWindow() {
        final int origX = getLocation().x;
        final int origY = getLocation().y;
        final int[] pos = {0};
        final int[] dir = {1};
        Timer shake = new Timer(28, null);
        shake.addActionListener(e -> {
            pos[0] += dir[0] * 8;
            if (Math.abs(pos[0]) > 14) dir[0] = -dir[0];
            setLocation(origX + pos[0], origY);
            if (Math.abs(pos[0]) < 2 && dir[0] < 0) {
                shake.stop();
                setLocation(origX, origY);
            }
        });
        shake.start();
    }

    private void styleBorderedField(JComponent field, Color roleColor) {
        Border normal  = new CompoundBorder(new LineBorder(UITheme.BORDER, 1, true),   new EmptyBorder(5, 12, 5, 12));
        Border focused = new CompoundBorder(new LineBorder(roleColor, 2, true), new EmptyBorder(4, 11, 4, 11));
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { field.setBorder(focused); }
            public void focusLost(FocusEvent e)   { field.setBorder(normal); }
        });
    }

    // ─── ROLE-SPECIFIC TEXT HELPERS ───────────────────────────────────────────

    private String getRoleTitle() {
        return switch (role) {
            case "ADMIN"   -> "Administrator Portal";
            case "TEACHER" -> "Faculty Portal";
            case "STUDENT" -> "Student Portal";
            default        -> "Login";
        };
    }

    private String getRoleBadge() {
        return switch (role) {
            case "ADMIN"   -> "ADMINISTRATOR";
            case "TEACHER" -> "FACULTY";
            case "STUDENT" -> "STUDENT";
            default        -> role;
        };
    }

    private String getRoleSubheading() {
        return switch (role) {
            case "ADMIN"   -> "Sign in with your administrator credentials";
            case "TEACHER" -> "Sign in to manage your classes and students";
            case "STUDENT" -> "Sign in to view your academic progress";
            default        -> "Sign in to your account";
        };
    }

    private String getUsernameLabel() {
        return switch (role) {
            case "STUDENT" -> "Student ID";
            case "ADMIN"   -> "Admin Username";
            default        -> "Employee ID / Username";
        };
    }

    private String[] getRoleFeatures() {
        return switch (role) {
            case "ADMIN" -> new String[]{
                "Full system management",
                "All student data access",
                "User account control",
                "School-wide reports"
            };
            case "TEACHER" -> new String[]{
                "Mark class attendance",
                "Record exam results",
                "Monitor class analytics",
                "Generate class reports"
            };
            default -> new String[]{
                "View your attendance",
                "Check exam results",
                "Track your performance",
                "Download your report"
            };
        };
    }

    private String getDemoHint() {
        return switch (role) {
            case "ADMIN"   -> "Username: <b>admin</b> &nbsp;|&nbsp; Password: <b>admin123</b>";
            case "TEACHER" -> "Username: <b>teacher</b> &nbsp;|&nbsp; Password: <b>teacher123</b>";
            case "STUDENT" -> "Student ID: <b>stu2024001</b> &nbsp;|&nbsp; Password: <b>student123</b>";
            default        -> "";
        };
    }
}
