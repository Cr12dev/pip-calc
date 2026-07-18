package com.pipcalculator.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Pip Calculator by Cr12dev v1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 500);
        setMinimumSize(new Dimension(700, 400));
        setLocationRelativeTo(null);

        setJMenuBar(buildMenuBar());
        add(new CalculationPanel());
    }

    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        JMenu helpMenu = new JMenu("Ayuda");
        JMenuItem aboutItem = new JMenuItem("Acerca de");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(
            this,
            "Pip Calculator v1.0\nCalculadora de posición para traders Forex.",
            "Acerca de",
            JOptionPane.INFORMATION_MESSAGE
        ));
        helpMenu.add(aboutItem);
        mb.add(helpMenu);
        return mb;
    }
}
