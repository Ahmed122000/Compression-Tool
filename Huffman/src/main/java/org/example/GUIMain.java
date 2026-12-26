package org.example;

import com.formdev.flatlaf.FlatDarkLaf;
import org.example.gui.MainFrame;

import javax.swing.*;


public class GUIMain {

    public static void main(String[] args) {
        //start frame
        FlatDarkLaf.setup();
        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });
    }
}