package com.ams.ui.common;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.table.JTableHeader;

/** Shared colors, fonts, and small Swing helpers used across every screen. */
public final class UIStyle {

    public static final Color PRIMARY      = new Color(0x2F, 0x5D, 0x9E);
    public static final Color PRIMARY_DARK = new Color(0x24, 0x47, 0x7A);
    public static final Color SIDEBAR_BG   = new Color(0x1F, 0x2A, 0x3B);
    public static final Color SIDEBAR_FG   = new Color(0xE8, 0xEC, 0xF2);
    public static final Color SIDEBAR_HOVER= new Color(0x2F, 0x3D, 0x53);
    public static final Color BACKGROUND   = new Color(0xF4, 0xF6, 0xFA);
    public static final Color CARD_BG      = Color.WHITE;
    public static final Color BORDER       = new Color(0xDD, 0xE3, 0xEC);
    public static final Color TEXT_DARK    = new Color(0x22, 0x27, 0x2E);
    public static final Color TEXT_MUTED   = new Color(0x6B, 0x74, 0x80);
    public static final Color DANGER       = new Color(0xC0, 0x39, 0x2B);
    public static final Color SUCCESS      = new Color(0x21, 0x8B, 0x45);
    public static final Color WARNING      = new Color(0xC7, 0x8A, 0x00);

    public static final Font FONT_BASE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 15);

    private UIStyle() { }

    public static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("control", BACKGROUND);
            UIManager.put("nimbusBase", PRIMARY);
            UIManager.put("nimbusBlueGrey", new Color(0xC9, 0xD4, 0xE0));
            UIManager.put("text", TEXT_DARK);
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException ignored) {
            // fall back to default look and feel
        }
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BASE);
        b.setBackground(Color.WHITE);
        b.setForeground(PRIMARY);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BASE);
        b.setBackground(new Color(0, 0, 0, 0));
        b.setForeground(PRIMARY);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setBackground(DANGER);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BASE);
        table.setRowHeight(26);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(0xDD, 0xE9, 0xFB));
        table.setSelectionForeground(TEXT_DARK);
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(0xEC, 0xF0, 0xF6));
        header.setForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(TEXT_DARK);
        return l;
    }

    public static JLabel sectionHeader(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_HEADER);
        l.setForeground(TEXT_DARK);
        return l;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return p;
    }
}
