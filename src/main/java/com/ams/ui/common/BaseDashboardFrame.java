package com.ams.ui.common;

import com.ams.service.AuthService;
import com.ams.ui.LoginFrame;
import com.ams.util.Session;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Common shell for the Admin/Teacher/Student dashboards: a left
 * navigation sidebar + a CardLayout content area on the right, plus a
 * top bar showing who's logged in and a Logout button.
 */
public abstract class BaseDashboardFrame extends JFrame {

    private final JPanel contentPanel = new JPanel(new CardLayout());
    private final JPanel sidebar = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    protected BaseDashboardFrame(String title) {
        super(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 680);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildSidebarWrapper(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(UIStyle.PRIMARY_DARK);
        top.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel welcome = new JLabel("Welcome, " + Session.getCurrentUser().getFullName() +
            "  (" + capitalize(Session.getCurrentUser().getRole()) + ")");
        welcome.setForeground(Color.WHITE);
        welcome.setFont(UIStyle.FONT_HEADER);
        top.add(welcome, BorderLayout.WEST);

        JButton logout = new JButton("Logout");
        logout.setFocusPainted(false);
        logout.addActionListener(e -> {
            new AuthService().logout();
            dispose();
            new LoginFrame().setVisible(true);
        });
        top.add(logout, BorderLayout.EAST);
        return top;
    }

    private JScrollPane buildSidebarWrapper() {
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        JScrollPane scroll = new JScrollPane(sidebar);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setPreferredSize(new Dimension(220, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /** Registers a nav entry: sidebar button + the panel it shows. */
    protected void addSection(String key, String label, JPanel panel) {
        contentPanel.add(panel, key);

        JButton btn = new JButton(label);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        btn.setBackground(UIStyle.SIDEBAR_BG);
        btn.setForeground(UIStyle.SIDEBAR_FG);
        btn.setFont(UIStyle.FONT_BASE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> showSection(key));
        sidebar.add(btn);
        navButtons.put(key, btn);
    }

    protected void addSidebarSpacer() {
        sidebar.add(Box.createVerticalStrut(14));
    }

    protected void showSection(String key) {
        CardLayout cl = (CardLayout) contentPanel.getLayout();
        cl.show(contentPanel, key);
        navButtons.forEach((k, b) -> b.setBackground(k.equals(key) ? UIStyle.SIDEBAR_HOVER : UIStyle.SIDEBAR_BG));
    }

    private String capitalize(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
