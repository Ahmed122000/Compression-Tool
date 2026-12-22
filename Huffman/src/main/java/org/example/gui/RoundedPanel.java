package org.example.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class RoundedPanel extends JPanel {

    private final int radius;

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    private Color borderColor = Color.decode("#1b3555");

    public RoundedPanel(int radius) {
        this.radius = radius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        RoundRectangle2D roundedRectangle = new RoundRectangle2D.Double(
                0, 0,
                getWidth() - 1,
                getHeight() - 1,
                radius,
                radius
        );

        g2.setColor(getBackground());
        g2.fill(roundedRectangle);
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(2));
        g2.draw(new RoundRectangle2D.Double(
                1, 1,
                getWidth() - 3,
                getHeight() - 3,
                radius,
                radius
                )
        );

        g2.dispose();
    }
}