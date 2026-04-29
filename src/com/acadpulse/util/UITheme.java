package com.acadpulse.util;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * UITheme.java - Centralized Design System for AcadPulse v2.0
 * Minimalistic, modern design inspired by top-tier SaaS/ERP portals.
 * Color system based on Tailwind CSS slate/blue scale.
 */
public class UITheme {

    // ─── CORE BACKGROUND & SURFACE ───────────────────────────────────────────
    public static final Color PRIMARY_BG     = new Color(248, 250, 252); // slate-50
    public static final Color SURFACE        = Color.WHITE;
    public static final Color SURFACE_RAISED = new Color(241, 245, 249); // slate-100

    // ─── BORDER ──────────────────────────────────────────────────────────────
    public static final Color BORDER         = new Color(226, 232, 240); // slate-200
    public static final Color BORDER_FOCUS   = new Color(99,  102, 241); // indigo-500 (focus rings)

    // ─── SIDEBAR (dark theme sidebar for contrast) ────────────────────────────
    public static final Color SIDEBAR_BG          = new Color(15,  23,  42);  // slate-900
    public static final Color SIDEBAR_HOVER       = new Color(30,  41,  59);  // slate-800
    public static final Color SIDEBAR_ACTIVE_BG   = new Color(37,  99, 235);  // blue-600
    public static final Color SIDEBAR_TEXT        = new Color(148, 163, 184); // slate-400
    public static final Color SIDEBAR_ACTIVE_TEXT = Color.WHITE;

    // ─── TEXT ─────────────────────────────────────────────────────────────────
    public static final Color TEXT_PRIMARY   = new Color(15,  23,  42);  // slate-900
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139); // slate-500
    public static final Color TEXT_MUTED     = new Color(148, 163, 184); // slate-400
    public static final Color TEXT_INVERSE   = Color.WHITE;

    // ─── BRAND ACCENT (blue) ─────────────────────────────────────────────────
    public static final Color ACCENT         = new Color(37,  99,  235); // blue-600
    public static final Color ACCENT_LIGHT   = new Color(219, 234, 254); // blue-100
    public static final Color ACCENT_DARK    = new Color(29,  78,  216); // blue-700

    // ─── SEMANTIC COLORS ─────────────────────────────────────────────────────
    public static final Color SUCCESS        = new Color(16,  185, 129); // emerald-500
    public static final Color SUCCESS_BG     = new Color(209, 250, 229); // emerald-100
    public static final Color WARNING        = new Color(245, 158, 11);  // amber-500
    public static final Color WARNING_BG     = new Color(254, 243, 199); // amber-100
    public static final Color DANGER         = new Color(239, 68,  68);  // red-500
    public static final Color DANGER_BG      = new Color(254, 226, 226); // red-100

    // ─── ROLE-SPECIFIC COLORS ────────────────────────────────────────────────
    public static final Color ADMIN_COLOR    = new Color(139, 92,  246); // violet-500
    public static final Color ADMIN_DARK     = new Color(109, 40,  217); // violet-700
    public static final Color ADMIN_LIGHT    = new Color(237, 233, 254); // violet-100

    public static final Color TEACHER_COLOR  = new Color(14,  165, 233); // sky-500
    public static final Color TEACHER_DARK   = new Color(2,   132, 199); // sky-700
    public static final Color TEACHER_LIGHT  = new Color(224, 242, 254); // sky-100

    public static final Color STUDENT_COLOR  = new Color(16,  185, 129); // emerald-500
    public static final Color STUDENT_DARK   = new Color(5,   150, 105); // emerald-700
    public static final Color STUDENT_LIGHT  = new Color(209, 250, 229); // emerald-100

    // ─── LEGACY ALIASES (backward compatibility) ─────────────────────────────
    public static final Color PRIMARY        = SIDEBAR_BG;
    public static final Color BG_LIGHT       = PRIMARY_BG;
    public static final Color BG_WHITE       = SURFACE;
    public static final Color BORDER_GRAY    = BORDER;

    // ─── TYPOGRAPHY ──────────────────────────────────────────────────────────
    public static final Font FONT_DISPLAY    = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FONT_HEADING    = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD  = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD,  11);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_MONO       = new Font("Consolas",  Font.PLAIN, 12);

    // ─── DIMENSIONS ──────────────────────────────────────────────────────────
    public static final int SIDEBAR_WIDTH  = 230;
    public static final int TOPBAR_HEIGHT  = 58;
    public static final int BUTTON_HEIGHT  = 36;
    public static final int FIELD_HEIGHT   = 38;

    // ─── FACTORY METHODS ─────────────────────────────────────────────────────

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, BUTTON_HEIGHT));
        btn.setOpaque(true);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(ACCENT_DARK); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(ACCENT); }
        });
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(SURFACE);
        btn.setForeground(ACCENT);
        btn.setBorder(new LineBorder(BORDER, 1, true));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, BUTTON_HEIGHT));
        btn.setOpaque(true);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(ACCENT_LIGHT); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(SURFACE); }
        });
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, BUTTON_HEIGHT));
        btn.setOpaque(true);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(new Color(220, 38, 38)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(DANGER); }
        });
        return btn;
    }

    public static JTextField styledField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setPreferredSize(new Dimension(200, FIELD_HEIGHT));
        field.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(5, 12, 5, 12)
        ));
        field.setBackground(SURFACE);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                field.setBorder(new CompoundBorder(
                    new LineBorder(ACCENT, 2, true),
                    new EmptyBorder(4, 11, 4, 11)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                field.setBorder(new CompoundBorder(
                    new LineBorder(BORDER, 1, true),
                    new EmptyBorder(5, 12, 5, 12)
                ));
            }
        });
        return field;
    }

    public static <T> JComboBox<T> styledCombo() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(FONT_BODY);
        combo.setBackground(SURFACE);
        combo.setPreferredSize(new Dimension(200, FIELD_HEIGHT));
        combo.setBorder(new LineBorder(BORDER, 1, true));
        return combo;
    }

    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(20, 24, 20, 24)
        ));
        return panel;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static JLabel titleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(SURFACE);
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);

        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setBackground(PRIMARY_BG);
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(0, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? SURFACE : PRIMARY_BG);
                    c.setForeground(TEXT_PRIMARY);
                }
                ((JLabel) c).setBorder(new EmptyBorder(0, 14, 0, 14));
                return c;
            }
        });
    }

    /** Returns the role color for the given role string. */
    public static Color getRoleColor(String role) {
        if (role == null) return ACCENT;
        return switch (role.toUpperCase()) {
            case "ADMIN"   -> ADMIN_COLOR;
            case "TEACHER" -> TEACHER_COLOR;
            case "STUDENT" -> STUDENT_COLOR;
            default        -> ACCENT;
        };
    }

    public static Color getRoleDarkColor(String role) {
        if (role == null) return ACCENT_DARK;
        return switch (role.toUpperCase()) {
            case "ADMIN"   -> ADMIN_DARK;
            case "TEACHER" -> TEACHER_DARK;
            case "STUDENT" -> STUDENT_DARK;
            default        -> ACCENT_DARK;
        };
    }

    public static Color getRoleLightColor(String role) {
        if (role == null) return ACCENT_LIGHT;
        return switch (role.toUpperCase()) {
            case "ADMIN"   -> ADMIN_LIGHT;
            case "TEACHER" -> TEACHER_LIGHT;
            case "STUDENT" -> STUDENT_LIGHT;
            default        -> ACCENT_LIGHT;
        };
    }

    public static void applyTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ex) { /* use default */ }
        }
        UIManager.put("Label.font",       FONT_BODY);
        UIManager.put("Button.font",      FONT_BUTTON);
        UIManager.put("TextField.font",   FONT_BODY);
        UIManager.put("ComboBox.font",    FONT_BODY);
        UIManager.put("Table.font",       FONT_BODY);
        UIManager.put("TableHeader.font", FONT_SMALL_BOLD);
        UIManager.put("TitledBorder.font",FONT_SUBHEADING);
        UIManager.put("Panel.background", PRIMARY_BG);
        UIManager.put("ScrollPane.background", PRIMARY_BG);
        UIManager.put("Viewport.background",   SURFACE);
    }
}
