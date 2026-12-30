package org.example.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.nio.file.Path;


public class OutputSelectionPanel extends JPanel {
    private JLabel outputDestination;
    private Path selectedDirectory;
    private final JButton browseButton;

    public OutputSelectionPanel() {

        //The Header
        JLabel heading = new  JLabel("SELECT OUTPUT DESTINATION:");
        heading.setForeground(Color.decode("#9bb0c9"));
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        //Browse Button
        browseButton = new JButton("Browse Directories");
        browseButton.setBackground(Color.decode("#078bff"));
        browseButton.setForeground(Color.WHITE);
        browseButton.setFocusPainted(false);
        browseButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        browseButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                browseButton.setBackground(Color.decode("#38a0ff"));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                browseButton.setBackground(Color.decode("#078bff"));
            }
        });
        browseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (selectedDirectory != null) {
                chooser.setCurrentDirectory(selectedDirectory.toFile());
            }
            int result = chooser.showOpenDialog(this);
            if(result == JFileChooser.APPROVE_OPTION) {
                selectedDirectory = chooser.getSelectedFile().toPath();
                this.outputDestination.setText(selectedDirectory.toString());
            }
        });

        //Panel used to control the size of the button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(browseButton);
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        //Output Destination
        outputDestination = new JLabel("No Directory Selected");
        outputDestination.setForeground(Color.decode("#9bb0c9"));
        outputDestination.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        outputDestination.setAlignmentX(Component.LEFT_ALIGNMENT);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.add(heading);
        this.add(Box.createVerticalStrut(20));
        this.add(buttonPanel);
        this.add(Box.createVerticalStrut(20));
        this.add(outputDestination);
        this.setPreferredSize(new Dimension(420, 220));
        }

    public Path getSelectedDirectory() {
        return selectedDirectory;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );
        RoundRectangle2D rect = new RoundRectangle2D.Double(
               5 ,5 , this.getWidth()-10, this.getHeight()-10, 20, 20
        );
        g2.setColor(Color.decode("#0c1930"));
        g2.fill(rect);
        g2.setColor(Color.decode("#1b3555"));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(rect);
        g2.dispose();
    }

    public void updateOutputDirectory(Path outputDirectory) {
        this.selectedDirectory = outputDirectory;

        if (outputDirectory == null) {
            outputDestination.setText("No Directory Selected");
            return;
        }

        outputDestination.setText(outputDirectory.toString());
    }

    public void disableBrowseButton(){
        this.browseButton.setEnabled(false);
    }

    public void enableBrowseButton(){
        this.browseButton.setEnabled(true);
    }
}

