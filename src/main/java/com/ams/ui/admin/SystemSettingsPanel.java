package com.ams.ui.admin;

import com.ams.dao.SettingsDAO;
import com.ams.dao.SystemLogDAO;
import com.ams.ui.common.UIStyle;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** "System Settings" use case: simple key/value config editor. */
public class SystemSettingsPanel extends JPanel {

    private final Map<String, JTextField> fields = new LinkedHashMap<>();
    private final JPanel formPanel = new JPanel(new GridBagLayout());
    private final JLabel status = new JLabel(" ");

    public SystemSettingsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(UIStyle.title("System Settings"), BorderLayout.NORTH);

        JPanel card = UIStyle.card();
        card.setLayout(new BorderLayout());
        formPanel.setOpaque(false);
        card.add(formPanel, BorderLayout.CENTER);

        JButton save = UIStyle.primaryButton("Save Settings");
        save.addActionListener(e -> saveSettings());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.add(save);
        bottom.add(status);
        card.add(bottom, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.setOpaque(false);
        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);

        loadSettings();
    }

    private void loadSettings() {
        formPanel.removeAll();
        fields.clear();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        try {
            Map<String, String> settings = new SettingsDAO().findAll();
            int row = 0;
            for (Map.Entry<String, String> entry : settings.entrySet()) {
                gbc.gridx = 0; gbc.gridy = row;
                JLabel label = new JLabel(prettify(entry.getKey()));
                label.setFont(UIStyle.FONT_BOLD);
                formPanel.add(label, gbc);

                gbc.gridx = 1; gbc.weightx = 1;
                JTextField field = new JTextField(entry.getValue(), 20);
                formPanel.add(field, gbc);
                fields.put(entry.getKey(), field);
                row++;
            }
        } catch (SQLException e) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Could not load settings: " + e.getMessage());
        }

        formPanel.revalidate();
        formPanel.repaint();
    }

    private void saveSettings() {
        try {
            SettingsDAO dao = new SettingsDAO();
            for (Map.Entry<String, JTextField> entry : fields.entrySet()) {
                dao.set(entry.getKey(), entry.getValue().getText().trim());
            }
            new SystemLogDAO().log(null, "Updated system settings");
            status.setForeground(UIStyle.SUCCESS);
            status.setText("Settings saved.");
        } catch (SQLException e) {
            status.setForeground(UIStyle.DANGER);
            status.setText("Could not save settings: " + e.getMessage());
        }
    }

    private String prettify(String key) {
        String[] parts = key.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(" ");
        }
        return sb.toString().trim() + ":";
    }
}
