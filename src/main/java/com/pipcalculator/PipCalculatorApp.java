package com.pipcalculator;

import com.pipcalculator.ui.MainFrame;

import javax.swing.*;

public class PipCalculatorApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                try {
                    UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                } catch (Exception ignored) {}
            }
            new MainFrame().setVisible(true);
        });
    }
}
