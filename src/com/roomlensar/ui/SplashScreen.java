
package com.roomlensar.ui;

import javax.swing.*;
import java.awt.*;

import com.roomlensar.config.AppConfig;

public class SplashScreen extends JFrame {

    public SplashScreen() {

        setTitle("RoomLens");
        setSize(650, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel();

        mainPanel.setBackground(AppConfig.PRIMARY);

        mainPanel.setLayout(new BoxLayout(
                mainPanel, BoxLayout.Y_AXIS
        ));

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        55, 40, 40, 40
                )
        );

        JLabel logo = new JLabel("RoomLens");
        logo.setFont(new Font(
                "SansSerif", Font.BOLD, 42
        ));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Smart Interior Layout Planner"
        );

        subtitle.setFont(new Font(
                "SansSerif", Font.PLAIN, 19
        ));

        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "Design smarter. Live better."
        );

        description.setForeground(
                new Color(220, 235, 225)
        );

        description.setAlignmentX(Component.CENTER_ALIGNMENT);

        JProgressBar progress = new JProgressBar();

        progress.setIndeterminate(true);

        progress.setMaximumSize(
                new Dimension(250, 8)
        );

        progress.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel loading = new JLabel(
                "Preparing your workspace..."
        );

        loading.setForeground(Color.WHITE);
        loading.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(logo);
        mainPanel.add(Box.createVerticalStrut(12));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(description);
        mainPanel.add(Box.createVerticalStrut(45));
        mainPanel.add(progress);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(loading);
        mainPanel.add(Box.createVerticalGlue());

        add(mainPanel);

        Timer timer = new Timer(2200, e -> {

            dispose();

            WorkspaceScreen workspace =
                    new WorkspaceScreen();

            workspace.setVisible(true);
        });

        timer.setRepeats(false);
        timer.start();
    }
}
