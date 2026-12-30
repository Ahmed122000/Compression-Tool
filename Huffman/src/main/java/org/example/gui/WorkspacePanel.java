package org.example.gui;

import org.example.controller.CompressionController;
import org.example.utils.Validator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;

public class WorkspacePanel extends JPanel {

    private final Validator validator;
    private final OperationPanel operationPanel;
    private final FileSelectionPanel fileSelectionPanel;
    private final OutputSelectionPanel outputSelectionPanel;
    private final ActionPanel actionPanel;
    private final CompressionController controller;
    public WorkspacePanel() {
        validator = new Validator();
        controller = new CompressionController();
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
            Path outputDirectory = outputSelectionPanel.getSelectedDirectory();

            if (selectedFile == null) {
                Notification.showError("Please select a file first!");
                return;
            }
            if(outputDirectory == null){
                Notification.showError("Please select a Folder to output first!");
                return;
            }

            if(
                   !compress && !validator.isValidDecompressedFile(selectedFile.toPath())
            ){
                Notification.showError("Invalid File to decompress");
                return;
            }

            if(
                    compress && !validator.isValidInputFilePath(selectedFile.toPath())
            ){
                Notification.showError("Invalid File to compress");
                return;
            }

            if(
                    !validator.isValidOutputDirectory(outputDirectory)
            ){
                Notification.showError("Invalid Directory to decompress file into");
                return;
            }

            this.disableAllButtons();
            new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground() throws Exception {
                    if (compress) {
                        controller.compress(selectedFile.toPath(), outputDirectory);
                    } else {
                        controller.decompress(selectedFile.toPath(), outputDirectory);
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        // Retrieves the result and rethrows any background exception.
                        get();

                        Notification.showSuccess(
                                compress
                                        ? "File compressed successfully"
                                        : "File decompressed successfully"
                        );
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        Notification.showError("The operation was interrupted.");

                    } catch (ExecutionException ex) {
                        Throwable cause = ex.getCause();

                        Notification.showError(
                                cause != null && cause.getMessage() != null
                                        ? cause.getMessage()
                                        : "An unexpected error occurred."
                        );
                    }finally{
                        enableAllButtons();
                    }
                }

            }.execute();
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

    private void disableAllButtons(){
        actionPanel.disableStartButton();
        operationPanel.disableOperationButtons();
        fileSelectionPanel.disableBrowseButton();
        outputSelectionPanel.disableBrowseButton();

    }

    private void enableAllButtons(){
        actionPanel.enableStartButton();
        operationPanel.enableOperationButtons();
        fileSelectionPanel.enableBrowseButton();
        outputSelectionPanel.enableBrowseButton();
    }
}
