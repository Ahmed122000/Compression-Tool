package org.example.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;

public class WorkspacePanel extends JPanel {

    private final OperationPanel operationPanel;
    private final FileSelectionPanel fileSelectionPanel;
    private final OutputSelectionPanel outputSelectionPanel;
    private final ActionPanel actionPanel;

    public WorkspacePanel() {
        this.setLayout(new BorderLayout());
        this.setBackground(Color.decode("#050d1b"));

        JPanel cardContainer = new JPanel();
        cardContainer.setLayout(new BoxLayout(cardContainer, BoxLayout.X_AXIS));
        cardContainer.setOpaque(false);

        operationPanel = new OperationPanel();
        fileSelectionPanel = new FileSelectionPanel();
        outputSelectionPanel = new OutputSelectionPanel();

        actionPanel = new ActionPanel();

        this.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        fileSelectionPanel.setAlignmentY(Component.TOP_ALIGNMENT);
        cardContainer.add(fileSelectionPanel);
        cardContainer.add(Box.createHorizontalStrut(20));
        outputSelectionPanel.setAlignmentY(Component.TOP_ALIGNMENT);
        cardContainer.add(outputSelectionPanel);
        this.add(operationPanel, BorderLayout.NORTH);
        this.add(cardContainer, BorderLayout.CENTER);
        this.add(actionPanel, BorderLayout.SOUTH);
        this.setActionPanelActionListener(e -> {
            File selectedFile = getSelectedFile();
            boolean compress = isCompressSelected();

            if (selectedFile == null) {
                Notification.showError("Please select a file first!");
                return;
            }
            if(outputSelectionPanel.getSelectedDirectory() == null){
                Notification.showError("Please select a Folder to output first!");
                return;
            }
        });

        this.setFileSelectionActionListener(e -> {
            File selectedFile = getSelectedFile();

            if (selectedFile != null) {
                outputSelectionPanel.updateOutputDirectory(
                        selectedFile.toPath().getParent()
                );
            }
        });
    }

    public boolean isCompressSelected() {
        return operationPanel.isCompressSelected();
    }

    public File getSelectedFile() {
        return fileSelectionPanel.getSelectedFile();
    }

    public void setActionPanelActionListener(ActionListener actionListener) {
        actionPanel.addActionListener(actionListener);
    }

    public void setFileSelectionActionListener(ActionListener actionListener){
        fileSelectionPanel.setActionListener(actionListener);
    }
}
