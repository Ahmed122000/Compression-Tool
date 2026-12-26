package org.example.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ActionPanel extends JPanel {

    private final JButton startButton;
    public ActionPanel(){
        startButton = new JButton("Start");
        startButton.setBackground(Color.decode("#078bff"));
        startButton.setForeground(Color.white);
        startButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        startButton.setPreferredSize(new Dimension(200, 45));
        startButton.setFocusPainted(false);
        startButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                startButton.setBackground(Color.decode("#38a0ff"));
                startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                startButton.setBackground(Color.decode("#078bff"));
            }

        });

        this.add(startButton);
        this.setOpaque(false);
    }

    public void addActionListener(ActionListener actionListener){
        startButton.addActionListener(actionListener);
    }

    public void enableStartButton(){
        this.startButton.setEnabled(true);
    }

    public void disableStartButton(){
        this.startButton.setEnabled(false);
    }
}
