package org.example.gui;

import javax.swing.*;

public class Notification {

    public static void showSuccess(String message){
        JOptionPane.showMessageDialog(null,message,"Success", JOptionPane.PLAIN_MESSAGE);
    }

    public static void showError(String message){
        JOptionPane.showMessageDialog(null,message,"Error", JOptionPane.ERROR_MESSAGE);
    }
}
