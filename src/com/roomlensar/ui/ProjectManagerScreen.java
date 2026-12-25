
package com.roomlensar.ui;

import com.roomlensar.models.ProjectData;
import com.roomlensar.storage.ProjectStorage;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class ProjectManagerScreen extends JFrame {

    private final ProjectData project;

    public ProjectManagerScreen(
            JFrame parent,
            ProjectData project) {

        this.project = project;

        setTitle("RoomLens - Project Manager");
        setSize(450, 250);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildUI();
    }

    private void buildUI() {

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel title = new JLabel(
                "Manage RoomLens Project",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 20));

        JButton saveButton = new JButton("Save Project");
        JButton loadButton = new JButton("Load Project");
        JButton closeButton = new JButton("Close");

        saveButton.addActionListener(e -> saveProject());
        loadButton.addActionListener(e -> loadProject());
        closeButton.addActionListener(e -> dispose());

        panel.add(title);
        panel.add(saveButton);
        panel.add(loadButton);
        panel.add(closeButton);

        add(panel);
    }

    private void saveProject() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save RoomLens Project");

        chooser.setSelectedFile(
                new File(project.getProjectName() + ".json")
        );

        if (chooser.showSaveDialog(this) ==
                JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".json")) {
                file = new File(file.getAbsolutePath() + ".json");
            }

            try {

                ProjectStorage.saveProject(
                        project,
                        file.getAbsolutePath()
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Project saved successfully!"
                );

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not save project:\n" + ex.getMessage(),
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void loadProject() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Open RoomLens Project");

        if (chooser.showOpenDialog(this) ==
                JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            try {

                ProjectData loaded =
                        ProjectStorage.loadProject(
                                file.getAbsolutePath()
                        );

                JOptionPane.showMessageDialog(
                        this,
                        "Project loaded successfully!\n"
                        + "Project: " + loaded.getProjectName()
                        + "\nRoom: "
                        + loaded.getRoomLength()
                        + " x "
                        + loaded.getRoomWidth()
                        + " ft"
                        + "\nFurniture items: "
                        + loaded.getFurniture().size()
                        + "\n\nThe project data has been read."
                        + " Connecting it to the editor is the next integration step."
                );

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not load project:\n" + ex.getMessage(),
                        "Load Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}

