package com.acadpulse.ui;

import com.acadpulse.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * RoleSelectionScreen.java - Application landing page.
 *
 * Shows three role cards (Administrator, Faculty, Student).
 * Clicking a card opens the role-specific login screen.
 *
 * Inspired by modern university ERP portals with a clean,
 * card-based, minimalistic design.
 */
public class RoleSelectionScreen extends JFrame {

    public RoleSelectionScreen() {
        initUI();
    }

    private void initUI() {
        setTitle("AcadPulse — Select Your Role");
        setSize(1000, 640);
        setMinimumSize(new Dimension(840, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SIDEBAR_BG);
        setContentPane(root);

        root.add(buildHeader(),    BorderLayout.NORTH);
        root.add(buildBody(),      BorderLayout.CENTER);
        root.add(buildFooter(),    BorderLayout.SOUTH);
    }

    // ─── HEADER ──────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setBackground(UITheme.SIDEBAR_BG);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(48, 0, 40, 0));

        // App name
        JLabel appName = new JLabel("AcadPulse");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 36));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Tagline
        JLabel tagline = new JLabel("Intelligent Student Analytics System");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagline.setForeground(UITheme.SIDEBAR_TEXT);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Prompt
        JPanel promptRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        promptRow.setOpaque(false);
        JSeparator sep1 = new JSeparator(SwingConstants.HORIZONTAL);
        sep1.setForeground(new Color(40, 55, 80));
        sep1.setPreferredSize(new Dimension(60, 1));
        JLabel prompt = new JLabel("Choose your role to sign in");
        prompt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        prompt.setForeground(new Color(100, 116, 139));
        JSeparator sep2 = new JSeparator(SwingConstants.HORIZONTAL);
        sep2.setForeground(new Color(40, 55, 80));
        sep2.setPreferredSize(new Dimension(60, 1));
        promptRow.add(sep1);
        promptRow.add(prompt);
        promptRow.add(sep2);

        header.add(appName);
        header.add(Box.createVerticalStrut(8));
        header.add(tagline);
        header.add(Box.createVerticalStrut(20));
        header.add(promptRow);
        return header;
    }

    // ─── BODY (role cards) ────────────────────────────────────────────────────

    private JPanel buildBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(UITheme.SIDEBAR_BG);
        body.setBorder(new EmptyBorder(8, 48, 32, 48));

        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsRow.setOpaque(false);

        cardsRow.add(buildRoleCard(
            "ADMIN",
            "Administrator",
            "Full system control",
            new String[]{"Manage all users & data", "System-wide analytics", "All student records", "School-level reports"},
            UITheme.ADMIN_COLOR,
            UITheme.ADMIN_LIGHT
        ));

        cardsRow.add(buildRoleCard(
            "TEACHER",
            "Faculty",
            "Teaching staff portal",
            new String[]{"Mark class attendance", "Enter exam results", "Class analytics & alerts", "Generate class reports"},
            UITheme.TEACHER_COLOR,
            UITheme.TEACHER_LIGHT
        ));

        cardsRow.add(buildRoleCard(
            "STUDENT",
            "Student",
            "Self-service portal",
            new String[]{"View my attendance", "Check my grades", "Performance analysis", "Download my report"},
            UITheme.STUDENT_COLOR,
            UITheme.STUDENT_LIGHT
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        body.add(cardsRow, gbc);
        return body;
    }

    private JPanel buildRoleCard(String roleCode, String roleName, String subtitle,
                                   String[] features, Color accent, Color lightBg) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(22, 34, 58));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(38, 55, 90), 1, true),
            new EmptyBorder(28, 28, 24, 28)
        ));

        // Role icon badge
        JPanel badge = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badge.setOpaque(false);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel badgeLbl = new JLabel(getRoleInitial(roleCode));
        badgeLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        badgeLbl.setForeground(accent);
        badgeLbl.setBackground(new Color(
            clamp(accent.getRed()   / 4),
            clamp(accent.getGreen() / 4),
            clamp(accent.getBlue()  / 4)
        ));
        badgeLbl.setOpaque(true);
        badgeLbl.setBorder(new EmptyBorder(6, 12, 6, 12));
        badge.add(badgeLbl);

        // Role name
        JLabel nameLbl = new JLabel(roleName);
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Subtitle
        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(UITheme.FONT_SMALL);
        subLbl.setForeground(UITheme.SIDEBAR_TEXT);
        subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Thin accent line
        JPanel accentLine = new JPanel();
        accentLine.setBackground(accent);
        accentLine.setMaximumSize(new Dimension(40, 3));
        accentLine.setPreferredSize(new Dimension(40, 3));
        accentLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Features
        JPanel featuresList = new JPanel();
        featuresList.setLayout(new BoxLayout(featuresList, BoxLayout.Y_AXIS));
        featuresList.setOpaque(false);
        featuresList.setAlignmentX(Component.LEFT_ALIGNMENT);
        featuresList.setBorder(new EmptyBorder(14, 0, 0, 0));
        for (String f : features) {
            JLabel fl = new JLabel("  ✓  " + f);
            fl.setFont(UITheme.FONT_SMALL);
            fl.setForeground(new Color(148, 163, 184));
            fl.setBorder(new EmptyBorder(3, 0, 3, 0));
            featuresList.add(fl);
        }

        // Login button
        JButton loginBtn = new JButton("Continue as " + roleName);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginBtn.setBackground(accent);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { loginBtn.setBackground(UITheme.getRoleDarkColor(roleCode)); }
            public void mouseExited(MouseEvent e)  { loginBtn.setBackground(accent); }
        });
        loginBtn.addActionListener(e -> openLogin(roleCode));

        card.add(badge);
        card.add(Box.createVerticalStrut(18));
        card.add(nameLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(subLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(accentLine);
        card.add(featuresList);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(22));
        card.add(loginBtn);

        // Hover: brighten card background + accent border
        Color normalBg   = new Color(22, 34, 58);
        Color hoverBg    = new Color(28, 44, 72);
        Border normalBdr = new CompoundBorder(
            new LineBorder(new Color(38, 55, 90), 1, true),
            new EmptyBorder(28, 28, 24, 28)
        );
        Border hoverBdr = new CompoundBorder(
            new LineBorder(accent, 1, true),
            new EmptyBorder(28, 28, 24, 28)
        );

        MouseAdapter hover = new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(hoverBg);
                card.setBorder(hoverBdr);
            }
            public void mouseExited(MouseEvent e) {
                card.setBackground(normalBg);
                card.setBorder(normalBdr);
            }
            public void mouseClicked(MouseEvent e) { openLogin(roleCode); }
        };
        card.addMouseListener(hover);
        return card;
    }

    // ─── FOOTER ──────────────────────────────────────────────────────────────

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        footer.setBackground(UITheme.SIDEBAR_BG);
        footer.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel v = new JLabel("AcadPulse v2.0");
        v.setFont(UITheme.FONT_SMALL);
        v.setForeground(new Color(60, 75, 100));

        JLabel sep = new JLabel("•");
        sep.setFont(UITheme.FONT_SMALL);
        sep.setForeground(new Color(60, 75, 100));

        JLabel copy = new JLabel("Intelligent Student Analytics");
        copy.setFont(UITheme.FONT_SMALL);
        copy.setForeground(new Color(60, 75, 100));

        footer.add(v); footer.add(sep); footer.add(copy);
        return footer;
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void openLogin(String role) {
        dispose();
        SwingUtilities.invokeLater(() -> {
            LoginScreen ls = new LoginScreen(role);
            ls.setVisible(true);
        });
    }

    private String getRoleInitial(String role) {
        return switch (role) {
            case "ADMIN"   -> "ADM";
            case "TEACHER" -> "FAC";
            case "STUDENT" -> "STU";
            default -> role.substring(0, 3).toUpperCase();
        };
    }

    private int clamp(int v) { return Math.max(0, Math.min(255, v)); }
}
