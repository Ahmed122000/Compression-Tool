package org.example.gui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class MainFrame extends JFrame {

    public MainFrame() {

        HeaderPanel headerPanel = new HeaderPanel();
        WorkspacePanel workspacePanel = new WorkspacePanel();

        this.setTitle("SAH | Compression Tool");
        this.setSize(1000, 700);
        this.setResizable(false);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Application icon
        URL iconURL = getClass().getResource(
                "/icons/SAH Compression Tool Icon.png"
        );

        if (iconURL != null) {
            this.setIconImage(new ImageIcon(iconURL).getImage());
        } else {
            System.err.println("Application icon not found!");
        }

        // Layout
        this.add(headerPanel, BorderLayout.NORTH);
        this.add(workspacePanel, BorderLayout.CENTER);

        this.getContentPane().setBackground(Color.decode("#050d1b"));

        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }
}