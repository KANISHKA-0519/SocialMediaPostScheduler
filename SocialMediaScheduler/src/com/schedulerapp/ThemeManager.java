package com.schedulerapp;

import javax.swing.*;
import java.awt.*;

public class ThemeManager {
    public static boolean darkMode = false; // Toggle this to switch themes

    // 🎨 Light mode colors
    private static final Color LIGHT_BG = new Color(204, 153, 255);
    private static final Color LIGHT_BUTTON = new Color(138, 43, 226);
    private static final Color LIGHT_BUTTON_HOVER = new Color(160, 82, 255);
    private static final Color LIGHT_FOREGROUND = Color.WHITE;
    private static final Color LIGHT_TABLE_BG = new Color(240, 230, 255);
    private static final Color LIGHT_TABLE_HEADER = new Color(150, 100, 200);

    // 🎨 Dark mode colors
    private static final Color DARK_BG = new Color(34, 34, 34);
    private static final Color DARK_BUTTON = new Color(70, 70, 70);
    private static final Color DARK_BUTTON_HOVER = new Color(100, 100, 100);
    private static final Color DARK_FOREGROUND = Color.WHITE;
    private static final Color DARK_TABLE_BG = new Color(50, 50, 50);
    private static final Color DARK_TABLE_HEADER = new Color(70, 70, 70);

    // Apply theme recursively to container
    public static void applyThemeTo(Container container) {
        Color bgColor = darkMode ? DARK_BG : LIGHT_BG;
        Color fgColor = darkMode ? DARK_FOREGROUND : LIGHT_FOREGROUND;

        container.setBackground(bgColor);

        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel panel) {
                panel.setOpaque(false);
                applyThemeTo(panel);
            } else if (comp instanceof JButton btn) {
                styleButton(btn);
            } else if (comp instanceof JToggleButton toggleBtn) {
                styleToggleButton(toggleBtn);
            } else if (comp instanceof JLabel lbl) {
                lbl.setForeground(fgColor);
            } else if (comp instanceof JTable table) {
                table.setBackground(darkMode ? DARK_TABLE_BG : LIGHT_TABLE_BG);
                table.setForeground(fgColor);
                table.getTableHeader().setBackground(darkMode ? DARK_TABLE_HEADER : LIGHT_TABLE_HEADER);
                table.getTableHeader().setForeground(fgColor);
            } else if (comp instanceof JScrollPane scroll) {
                applyThemeTo(scroll.getViewport());
            }
        }

        container.repaint();
    }

    // Style JButton
    public static void styleButton(JButton btn) {
        Color buttonBg = darkMode ? DARK_BUTTON : LIGHT_BUTTON;
        Color buttonHover = darkMode ? DARK_BUTTON_HOVER : LIGHT_BUTTON_HOVER;
        Color fgColor = darkMode ? DARK_FOREGROUND : LIGHT_FOREGROUND;

        btn.setBackground(buttonBg);
        btn.setForeground(fgColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(fgColor, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(buttonHover);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(buttonBg);
            }
        });
    }

    // Style JToggleButton
    public static void styleToggleButton(JToggleButton btn) {
        Color buttonBg = darkMode ? DARK_BUTTON : LIGHT_BUTTON;
        Color buttonHover = darkMode ? DARK_BUTTON_HOVER : LIGHT_BUTTON_HOVER;
        Color fgColor = darkMode ? DARK_FOREGROUND : LIGHT_FOREGROUND;

        btn.setBackground(buttonBg);
        btn.setForeground(fgColor);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(fgColor, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(buttonHover);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!btn.isSelected()) {
                    btn.setBackground(buttonBg);
                }
            }
        });

        btn.addChangeListener(e -> {
            if (btn.isSelected()) {
                btn.setBackground(buttonHover);
            } else {
                btn.setBackground(buttonBg);
            }
        });
    }

    // GradientPanel inner class
    public static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            int w = getWidth();
            int h = getHeight();
            Color color1 = darkMode ? DARK_BG : new Color(102, 0, 204);
            Color color2 = darkMode ? DARK_TABLE_BG : new Color(204, 153, 255);
            GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    // Helper methods to get current colors
    public static Color getButtonColor() {
        return darkMode ? DARK_BUTTON : LIGHT_BUTTON;
    }

    public static Color getForeground() {
        return darkMode ? DARK_FOREGROUND : LIGHT_FOREGROUND;
    }

    public static Color getTableBackground() {
        return darkMode ? DARK_TABLE_BG : LIGHT_TABLE_BG;
    }
}
