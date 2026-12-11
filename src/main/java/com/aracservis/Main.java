package com.aracservis;

import com.aracservis.db.DatabaseManager;
import com.aracservis.ui.LoginFrame;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        DatabaseManager.getInstance();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}