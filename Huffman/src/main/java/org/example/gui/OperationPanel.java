package org.example.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class OperationPanel extends JPanel {

    private final JRadioButton compress;
    private final JRadioButton decompress;
    private final RoundedPanel compressCard=new RoundedPanel(20);
    private final RoundedPanel decompressCard=new RoundedPanel(20);

    public OperationPanel(){

        //heading section
        JLabel heading = new JLabel("Select Operation");
        heading.setForeground(Color.decode("#38a9ff"));
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

        //Compress button
        compress = new JRadioButton("Compress");
        compress.setOpaque(false);
        compress.setForeground(Color.white);
        compress.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        compress.setAlignmentX(Component.LEFT_ALIGNMENT);
        compress.addItemListener(e -> {
           if(compress.isSelected()){
               updateCardBorder(compressCard, Color.decode("#078bff"));
           }else{
               updateCardBorder(compressCard, Color.decode("#1b3555"));
           }
        });

        //compress Description
        JLabel compressDescription =
                new JLabel("Reduce file size using Huffman coding");
        compressDescription.setForeground(Color.decode("#9bb0c9"));
        compressDescription.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        compressDescription.setAlignmentX(Component.LEFT_ALIGNMENT);
        makeClickable(compressDescription, compress);


        //compress Panel
        JPanel compressContentPanel = new JPanel();
        compressContentPanel.setOpaque(false);
        compressContentPanel.setLayout(new BoxLayout(compressContentPanel, BoxLayout.Y_AXIS));
        compressContentPanel.add(compress);
        compressContentPanel.add(compressDescription);
        makeClickable(compressContentPanel, compress);

        //Compress Card
        compressCard.setBackground(Color.decode("#0c1930"));
        compressCard.setPreferredSize(new Dimension(250, 100));
        compressCard.add(compressContentPanel, BorderLayout.CENTER);
        compressCard.setBorderColor(Color.decode("#1b3555"));
        makeClickable(compressCard, compress);

        //Decompress button
        decompress = new JRadioButton("Decompress");
        decompress.setOpaque(false);
        decompress.setForeground(Color.white);
        decompress.setFont(new Font(Font.SANS_SERIF, Font.BOLD,  16));
        decompress.setAlignmentX(Component.LEFT_ALIGNMENT);
        decompress.addItemListener(e -> {
            if(decompress.isSelected()){
                updateCardBorder(decompressCard, Color.decode("#078bff"));
            }else{
                updateCardBorder(decompressCard, Color.decode("#1b3555"));
            }
        });
        //Decompress Description
        JLabel decompressDescription =
                new JLabel("Restore the original file from compressed data");
        decompressDescription.setForeground(Color.decode("#9bb0c9"));
        decompressDescription.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        decompressDescription.setAlignmentX(Component.LEFT_ALIGNMENT);
        makeClickable(decompressDescription, decompress);

        //decompress Panel
        JPanel decompressContentPanel = new JPanel();
        decompressContentPanel.setOpaque(false);
        decompressContentPanel.setLayout(new BoxLayout(decompressContentPanel, BoxLayout.Y_AXIS));
        decompressContentPanel.add(decompress);
        decompressContentPanel.add(decompressDescription);
        makeClickable(decompressContentPanel, decompress);

        //Decompress card
        decompressCard.setBackground(Color.decode("#0c1930"));
        decompressCard.setPreferredSize(new Dimension(300, 100));
        decompressCard.add(decompressContentPanel, BorderLayout.CENTER);
        decompressCard.setBorderColor(Color.decode("#1b3555"));
        makeClickable(decompressCard, decompress);

        //Add buttons group (to connect both radio button together)
        ButtonGroup group = new ButtonGroup();
        group.add(compress);
        group.add(decompress);
        compress.setSelected(true);

        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        optionsPanel.setOpaque(false);
        optionsPanel.add(compressCard);
        optionsPanel.add(decompressCard);


        //buttons.setOpaque(false);
        this.setLayout(new BorderLayout());
        this.setBackground(Color.decode("#050d1b"));
        this.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        this.add(heading, BorderLayout.NORTH);
        this.add(optionsPanel, BorderLayout.CENTER);
    }

    public boolean isCompressSelected(){
        return compress.isSelected();
    }

    public void disableOperationButtons(){
        this.compress.setEnabled(false);
        this.decompress.setEnabled(false);
    }

    public void enableOperationButtons(){
        this.compress.setEnabled(true);
        this.decompress.setEnabled(true);
    }
    private void updateCardBorder(RoundedPanel card, Color color) {
        card.setBorderColor(color);
    }

    private void makeClickable(JComponent component, JRadioButton button) {
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                button.setSelected(true);
            }
        });
    }
}
