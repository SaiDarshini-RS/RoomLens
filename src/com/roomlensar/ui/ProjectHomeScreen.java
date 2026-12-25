package com.roomlensar.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ProjectHomeScreen extends JFrame {

    private static final Color BACKGROUND =
            new Color(243, 246, 250);

    private static final Color NAVY =
            new Color(25, 42, 70);

    private static final Color BLUE =
            new Color(55, 115, 210);

    private static final Color GREEN =
            new Color(35, 155, 115);

    private static final Color RED =
            new Color(210, 75, 75);

    private static final Color TEXT =
            new Color(40, 50, 65);

    public ProjectHomeScreen() {

        setTitle("RoomLens - Home");
        setSize(900, 620);
        setMinimumSize(new Dimension(750, 540));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createInterface();
    }

    private void createInterface() {

        JPanel main = new JPanel(new BorderLayout(0, 25));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(25, 35, 25, 35));

        // HEADER

        JPanel header = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        header.setBackground(NAVY);
        header.setBorder(
                new EmptyBorder(32, 15, 32, 15)
        );

        JLabel title = new JLabel(
                "ROOMLENS",
                SwingConstants.CENTER
        );

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 38)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "Your Personal Interior Layout Planner",
                SwingConstants.CENTER
        );

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 16)
        );

        subtitle.setForeground(
                new Color(215, 225, 240)
        );

        header.add(title);
        header.add(subtitle);

        // WELCOME SECTION

        JPanel welcomePanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        welcomePanel.setOpaque(false);

        JLabel welcome = new JLabel(
                "Welcome to RoomLens",
                SwingConstants.CENTER
        );

        welcome.setFont(
                new Font("Segoe UI", Font.BOLD, 25)
        );

        welcome.setForeground(TEXT);

        JLabel description = new JLabel(
                "Plan your space, arrange furniture and bring your room ideas to life.",
                SwingConstants.CENTER
        );

        description.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        description.setForeground(
                new Color(100, 110, 125)
        );

        welcomePanel.add(welcome);
        welcomePanel.add(description);

        // ACTION CARDS

        JPanel cards = new JPanel(
                new GridLayout(1, 3, 20, 0)
        );

        cards.setOpaque(false);

        JPanel newCard = createActionCard(
                "＋",
                "Create New Project",
                "Start with a new room and build your interior layout.",
                BLUE,
                e -> {
                    SplashScreen splash = new SplashScreen();
                    splash.setVisible(true);
                    dispose();
                }
        );

        JPanel loadCard = createActionCard(
                "↗",
                "Load Existing Project",
                "Open a saved project and continue your design.",
                GREEN,
                e -> {
                    ProjectLoaderScreen loader =
                            new ProjectLoaderScreen(this);

                    loader.setVisible(true);
                }
        );

        JPanel exitCard = createActionCard(
                "×",
                "Exit RoomLens",
                "Close the application when you are finished.",
                RED,
                e -> confirmExit()
        );

        cards.add(newCard);
        cards.add(loadCard);
        cards.add(exitCard);

        // CENTER

        JPanel center = new JPanel(
                new BorderLayout(0, 30)
        );

        center.setOpaque(false);

        center.add(
                welcomePanel,
                BorderLayout.NORTH
        );

        center.add(
                cards,
                BorderLayout.CENTER
        );

        // FOOTER

        JLabel footer = new JLabel(
                "ROOMLENS  |  Smart Interior Planning",
                SwingConstants.CENTER
        );

        footer.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        footer.setForeground(
                new Color(130, 140, 155)
        );

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        setContentPane(main);
    }

    // ACTION CARD DESIGN

    private JPanel createActionCard(
            String symbol,
            String heading,
            String description,
            Color accent,
            java.awt.event.ActionListener action
    ) {

        JPanel card = new JPanel(
                new BorderLayout(10, 15)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 238)
                        ),
                        new EmptyBorder(25, 15, 25, 15)
                )
        );

        // ICON

        JLabel icon = new JLabel(
                symbol,
                SwingConstants.CENTER
        );

        icon.setFont(
                new Font("Segoe UI Symbol", Font.BOLD, 45)
        );

        icon.setForeground(accent);

        // TITLE

        JLabel title = new JLabel(
                heading,
                SwingConstants.CENTER
        );

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );

        title.setForeground(TEXT);

        // DESCRIPTION

        JLabel detail = new JLabel(
                "<html><div style='text-align:center;'>"
                        + description
                        + "</div></html>",
                SwingConstants.CENTER
        );

        detail.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        detail.setForeground(
                new Color(115, 125, 140)
        );

        // BUTTON

        JButton button = new JButton(heading);

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(accent);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.setPreferredSize(
                new Dimension(210, 43)
        );

        button.addActionListener(action);

        // TEXT PANEL

        JPanel textPanel = new JPanel(
                new GridLayout(2, 1, 5, 8)
        );

        textPanel.setOpaque(false);

        textPanel.add(title);
        textPanel.add(detail);

        // BUTTON PANEL

        JPanel buttonPanel = new JPanel();

        buttonPanel.setOpaque(false);

        buttonPanel.add(button);

        card.add(icon, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    // EXIT CONFIRMATION

    private void confirmExit() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit RoomLens?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
