package com.ams;

import com.ams.ui.LoginFrame;
import com.ams.ui.common.UIStyle;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        UIStyle.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
