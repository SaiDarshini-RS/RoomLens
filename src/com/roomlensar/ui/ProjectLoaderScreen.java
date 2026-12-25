package com.roomlensar.ui;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.FurniturePlacement;
import com.roomlensar.models.ProjectData;
import com.roomlensar.models.Room;
import com.roomlensar.storage.ProjectStorage;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ProjectLoaderScreen extends JFrame {

    private final JFrame parent;

    private static final Color NAVY =
            new Color(29, 43, 63);

    private static final Color BLUE =
            new Color(48, 112, 190);

    private static final Color BACKGROUND =
            new Color(243, 246, 250);

    private JLabel selectedFileLabel;

    public ProjectLoaderScreen(JFrame parent) {

        this.parent = parent;

        setTitle("RoomLens - Load Project");
        setSize(650, 430);
        setMinimumSize(new Dimension(550, 380));
        setLocationRelativeTo(parent);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildUI();
    }

    // --------------------------------------------------
    // MAIN INTERFACE
    // --------------------------------------------------

    private void buildUI() {

        JPanel main = new JPanel(new BorderLayout(15, 15));

        main.setBackground(BACKGROUND);

        main.setBorder(
                new EmptyBorder(25, 30, 25, 30)
        );

        // HEADER

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        JPanel headingText = new JPanel();

        headingText.setOpaque(false);

        headingText.setLayout(
                new BoxLayout(
                        headingText,
                        BoxLayout.Y_AXIS
                )
        );

        JLabel title = new JLabel("Open Your Project");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 27)
        );

        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Continue working on a previously saved room design."
        );

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        subtitle.setForeground(
                new Color(110, 120, 135)
        );

        headingText.add(title);

        headingText.add(
                Box.createVerticalStrut(7)
        );

        headingText.add(subtitle);

        JLabel brand = new JLabel("ROOMLENS");

        brand.setFont(
                new Font("Segoe UI", Font.BOLD, 17)
        );

        brand.setForeground(BLUE);

        header.add(
                headingText,
                BorderLayout.WEST
        );

        header.add(
                brand,
                BorderLayout.EAST
        );

        // FILE SELECTION CARD

        JPanel fileCard = new JPanel(
                new BorderLayout(12, 15)
        );

        fileCard.setBackground(Color.WHITE);

        fileCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 231, 239)
                        ),
                        new EmptyBorder(22, 22, 22, 22)
                )
        );

        JLabel cardTitle = new JLabel(
                "Select a saved RoomLens project"
        );

        cardTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 17)
        );

        cardTitle.setForeground(NAVY);

        JLabel description = new JLabel(
                "<html>"
                + "Choose a project file from your computer. "
                + "RoomLens will restore your room dimensions, "
                + "furniture list, and saved furniture positions."
                + "</html>"
        );

        description.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        description.setForeground(
                new Color(100, 110, 125)
        );

        selectedFileLabel = new JLabel(
                "No project file selected"
        );

        selectedFileLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        selectedFileLabel.setForeground(
                new Color(115, 125, 140)
        );

        selectedFileLabel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 237)
                        ),
                        new EmptyBorder(12, 12, 12, 12)
                )
        );

        JPanel information = new JPanel();

        information.setOpaque(false);

        information.setLayout(
                new BoxLayout(
                        information,
                        BoxLayout.Y_AXIS
                )
        );

        information.add(cardTitle);

        information.add(
                Box.createVerticalStrut(10)
        );

        information.add(description);

        information.add(
                Box.createVerticalStrut(20)
        );

        information.add(selectedFileLabel);

        fileCard.add(
                information,
                BorderLayout.CENTER
        );

        // BUTTONS

        JPanel buttonPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        10,
                        5
                )
        );

        buttonPanel.setOpaque(false);

        JButton closeButton = createButton(
                "Close",
                new Color(115, 125, 140)
        );

        JButton browseButton = createButton(
                "Browse Projects",
                BLUE
        );

        closeButton.addActionListener(e -> dispose());

        browseButton.addActionListener(e -> openProject());

        buttonPanel.add(closeButton);
        buttonPanel.add(browseButton);

        // FOOTER

        JLabel footer = new JLabel(
                "Supported project format: JSON (.json)"
        );

        footer.setFont(
                new Font("Segoe UI", Font.PLAIN, 11)
        );

        footer.setForeground(
                new Color(130, 138, 150)
        );

        JPanel bottom = new JPanel(
                new BorderLayout()
        );

        bottom.setOpaque(false);

        bottom.add(
                footer,
                BorderLayout.WEST
        );

        bottom.add(
                buttonPanel,
                BorderLayout.EAST
        );

        main.add(
                header,
                BorderLayout.NORTH
        );

        main.add(
                fileCard,
                BorderLayout.CENTER
        );

        main.add(
                bottom,
                BorderLayout.SOUTH
        );

        setContentPane(main);
    }

    // --------------------------------------------------
    // BUTTON STYLE
    // --------------------------------------------------

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        button.setForeground(Color.WHITE);

        button.setBackground(color);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.setPreferredSize(
                new Dimension(155, 40)
        );

        return button;
    }

    // --------------------------------------------------
    // OPEN PROJECT FILE
    // --------------------------------------------------

    private void openProject() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Select RoomLens Project"
        );

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "RoomLens JSON Projects (*.json)",
                        "json"
                )
        );

        chooser.setAcceptAllFileFilterUsed(false);

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (file == null || !file.isFile()) {

            showError(
                    "Please select a valid project file."
            );

            return;
        }

        selectedFileLabel.setText(
                "<html><b>Selected:</b> "
                + escapeHtml(file.getName())
                + "<br><br>"
                + escapeHtml(file.getAbsolutePath())
                + "</html>"
        );

        loadProject(file);
    }

    // --------------------------------------------------
    // LOAD PROJECT DATA
    // --------------------------------------------------

    private void loadProject(File file) {

        try {

            ProjectData project =
                    ProjectStorage.loadProject(
                            file.getAbsolutePath()
                    );

            if (project == null) {

                throw new IOException(
                        "The selected file does not contain a valid project."
                );
            }

            if (project.getFurniture() == null) {

                throw new IOException(
                        "The project does not contain a furniture list."
                );
            }

            Room room = project.createRoom();

            if (room == null) {

                throw new IOException(
                        "The room information could not be restored."
                );
            }

            ArrayList<Furniture> furniture =
                    project.getFurniture();

            ArrayList<FurniturePlacement> placements =
                    project.getPlacements();

            if (placements == null) {
                placements = new ArrayList<>();
            }

            // ROOM PHOTOGRAPH PREVIEW

            RoomImagePanel imagePanel =
                    new RoomImagePanel(
                            room.getImagePath()
                    );

            JOptionPane.showMessageDialog(
                    this,
                    imagePanel,
                    "Room Photograph",
                    JOptionPane.PLAIN_MESSAGE
            );

            // Preserve any photograph change made in the preview.

            room.setImagePath(
                    imagePanel.getImagePath()
            );

            // PROJECT INFORMATION

            String projectName = project.getProjectName();

            if (projectName == null
                    || projectName.trim().isEmpty()) {

                projectName = file.getName();
            }

            String summary =
                    "Project loaded successfully!\n\n"
                    + "Name: " + projectName
                    + "\nRoom: "
                    + room.getLength()
                    + " × "
                    + room.getWidth()
                    + " ft"
                    + "\nFurniture items: "
                    + furniture.size()
                    + "\nSaved positions: "
                    + placements.size();

            JOptionPane.showMessageDialog(
                    this,
                    summary,
                    "Project Loaded",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // OPEN AUTO LAYOUT SCREEN

            AutoLayoutScreen screen =
                    new AutoLayoutScreen(
                            this,
                            room,
                            furniture,
                            placements
                    );

            screen.setVisible(true);

            setVisible(false);

        } catch (IOException | RuntimeException ex) {

            showError(
                    "Unable to load project:\n"
                    + ex.getMessage()
            );
        }
    }

    // --------------------------------------------------
    // ERROR MESSAGE
    // --------------------------------------------------

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Project Loading Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // --------------------------------------------------
    // HTML TEXT ESCAPING
    // --------------------------------------------------

    private String escapeHtml(String value) {

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
