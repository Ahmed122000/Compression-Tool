package org.example.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;


public class FileSelectionPanel extends JPanel {
    private final JLabel fileNameLabel;
    private File selectedFile;
    private final JLabel fileSizeLabel;
    private ActionListener actionListener;

    private final JButton browseButton;
    public FileSelectionPanel() {
        JLabel heading = new  JLabel("SELECT FILE:");
        heading.setForeground(Color.decode("#9bb0c9"));
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        browseButton = new JButton("Browse Files");
        browseButton.setBackground(Color.decode("#078bff"));
        browseButton.setForeground(Color.WHITE);
        browseButton.setFocusPainted(false);
        browseButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(browseButton);
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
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

        fileNameLabel = new JLabel("No file selected");
        fileNameLabel.setForeground(Color.decode("#9bb0c9"));
        fileNameLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        fileNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        fileSizeLabel = new JLabel("Size: --");
        fileSizeLabel.setForeground(Color.decode("#9bb0c9"));
        fileSizeLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        fileSizeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        browseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (selectedFile != null) {
                chooser.setCurrentDirectory(selectedFile.getParentFile());
            }
            int result = chooser.showOpenDialog(this);
            if(result == JFileChooser.APPROVE_OPTION) {
                selectedFile = chooser.getSelectedFile();
                fileNameLabel.setText(selectedFile.getName());
                fileSizeLabel.setText("Size: " + formatFileSize(selectedFile.length()));
                if(actionListener != null) {
                    actionListener.actionPerformed(null);
                }
            }
        });

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setOpaque(false);
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.add(heading);
        this.add(Box.createVerticalStrut(20));
        this.add(buttonPanel);
        this.add(Box.createVerticalStrut(20));
        this.add(fileNameLabel);
        this.add(fileSizeLabel);
        this.setPreferredSize(new Dimension(420, 220));
        }

    public File getSelectedFile() {
        return selectedFile;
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

    private String formatFileSize(long bytes) {
        String[] size = {"bytes", "kB", "MB", "GB", "TB"};
        int index = 0;
        double convertedSize = bytes;
        while(convertedSize >= 1024 && index < size.length-1) {
            convertedSize /= 1024;
            index++;
        }
        return String.format("%.2f %s", convertedSize, size[index]);
    }

    public void disableBrowseButton(){
        this.browseButton.setEnabled(false);
    }

    public void enableBrowseButton(){
        this.browseButton.setEnabled(true);
    }

    public void setActionListener(ActionListener actionListener) {
        this.actionListener = actionListener;
    }
}

