package org.example.gui;

import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {

    public HeaderPanel(){
        this.setLayout(new BorderLayout());
        JLabel logo =  new JLabel("SAH");
        logo.setForeground(Color.decode("#078bff"));
        logo.setFont(new Font(Font.SANS_SERIF,Font.BOLD,28));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        this.add(logo, BorderLayout.WEST);

        JPanel title = new JPanel();
        title.setLayout(new BoxLayout(title, BoxLayout.Y_AXIS));
        JLabel mainTitle =  new JLabel("Compress Tool");
        mainTitle.setForeground(Color.white);
        mainTitle.setFont(new Font(Font.SANS_SERIF,Font.BOLD,22));
        JLabel subTitle = new JLabel("HUFFMAN EDITION");
        subTitle.setForeground(Color.decode("#38a9ff"));
        subTitle.setFont(new Font(Font.SANS_SERIF,Font.BOLD,10));
        title.add(mainTitle);
        title.add(subTitle);
        title.setBackground(Color.decode("#050d1b"));
        title.setOpaque(false);
        this.setOpaque(true);

        this.add(title, BorderLayout.CENTER);
        this.setPreferredSize(new Dimension(0, 100));
        this.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
    }
}
