
package com.roomlensar.ui;

import javax.swing.*;
import java.awt.*;

import com.roomlensar.config.AppConfig;

public class WorkspaceScreen extends JFrame {

    public WorkspaceScreen() {

        setTitle("RoomLens - Workspace");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel();

        sidebar.setBackground(AppConfig.PRIMARY);

        sidebar.setPreferredSize(
                new Dimension(220, 700)
        );

        sidebar.setLayout(new BoxLayout(
                sidebar, BoxLayout.Y_AXIS
        ));

        sidebar.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 20, 20, 20
                )
        );

        JLabel logo = new JLabel("RoomLens");

        logo.setFont(new Font(
                "SansSerif", Font.BOLD, 23
        ));

        logo.setForeground(Color.WHITE);

        sidebar.add(logo);

        sidebar.add(Box.createVerticalStrut(50));

        addMenuButton(sidebar, "Dashboard");
        addMenuButton(sidebar, "My Projects");
        addMenuButton(sidebar, "Furniture Catalog");
        addMenuButton(sidebar, "Suggestions");
        addMenuButton(sidebar, "Settings");

        JPanel content = new JPanel(
                new BorderLayout(20, 20)
        );

        content.setBackground(AppConfig.BACKGROUND);

        content.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 35, 35, 35
                )
        );

        JPanel header = new JPanel();

        header.setOpaque(false);

        header.setLayout(new BoxLayout(
                header, BoxLayout.Y_AXIS
        ));

        JLabel welcome = new JLabel(
                "Welcome to RoomLens!"
        );

        welcome.setFont(AppConfig.TITLE_FONT);

        welcome.setForeground(AppConfig.TEXT);

        JLabel description = new JLabel(
                "Plan your dream room with intelligent design suggestions."
        );

        description.setForeground(AppConfig.MUTED);

        header.add(welcome);

        header.add(Box.createVerticalStrut(10));

        header.add(description);

        JPanel projectCard = new JPanel();

        projectCard.setBackground(Color.WHITE);

        projectCard.setLayout(new BoxLayout(
                projectCard, BoxLayout.Y_AXIS
        ));

        projectCard.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 35, 35, 35
                )
        );

        JLabel cardTitle = new JLabel(
                "Create Your Interior Design Project"
        );

        cardTitle.setFont(AppConfig.HEADING_FONT);

        JLabel cardDescription = new JLabel(
                "Upload your room photo and enter its dimensions."
        );

        JButton createButton = new JButton(
                "+ Create New Project"
        );

        createButton.setBackground(AppConfig.PRIMARY);

        createButton.setForeground(Color.WHITE);

        createButton.setFocusPainted(false);

        createButton.addActionListener(
                e -> openUploadScreen()
        );

        projectCard.add(cardTitle);

        projectCard.add(Box.createVerticalStrut(15));

        projectCard.add(cardDescription);

        projectCard.add(Box.createVerticalStrut(25));

        projectCard.add(createButton);

        content.add(header, BorderLayout.NORTH);

        content.add(projectCard, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);

        add(content, BorderLayout.CENTER);
    }

    private void addMenuButton(
            JPanel sidebar, String name) {

        JButton button = new JButton(name);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
                new Dimension(190, 45)
        );

        button.setBackground(AppConfig.PRIMARY);

        button.setForeground(Color.WHITE);

        button.setBorderPainted(false);

        button.setFocusPainted(false);

        sidebar.add(button);

        sidebar.add(Box.createVerticalStrut(12));
    }

    private void openUploadScreen() {

        UploadScreen upload =
                new UploadScreen(this);

        upload.setVisible(true);

        setVisible(false);
    }
}
