package com.ams;

import javax.swing.SwingUtilities;

import com.ams.ui.LoginFrame;
import com.ams.ui.common.UIStyle;

public class Main {
    public static void main(String[] args) {
        UIStyle.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
