package com.roomlensar.ui;

import com.roomlensar.config.AppConfig;
import com.roomlensar.engine.AutoLayoutEngine;
import com.roomlensar.engine.AutoLayoutEngine.LayoutOption;
import com.roomlensar.engine.AutoLayoutEngine.Placement;
import com.roomlensar.models.Furniture;
import com.roomlensar.models.FurniturePlacement;
import com.roomlensar.models.ProjectData;
import com.roomlensar.models.Room;
import com.roomlensar.storage.ProjectStorage;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AutoLayoutScreen extends JFrame {

    private final JFrame parent;
    private final Room room;
    private final ArrayList<Furniture> furniture;
    private final ArrayList<FurniturePlacement> loadedPlacements;

    private List<LayoutOption> options;
    private JComboBox<String> optionCombo;
    private JTextArea detailsArea;
    private JLabel scoreLabel;

    public AutoLayoutScreen(JFrame parent, Room room,
                            ArrayList<Furniture> furniture) {
        this(parent, room, furniture, null);
    }

    public AutoLayoutScreen(JFrame parent, Room room,
                            ArrayList<Furniture> furniture,
                            ArrayList<FurniturePlacement> savedPlacements) {
        this.parent = parent;
        this.room = room;
        this.furniture = new ArrayList<>(furniture);
        this.loadedPlacements = savedPlacements == null
                ? new ArrayList<>() : new ArrayList<>(savedPlacements);

        setTitle("RoomLens - Automatic Layout Suggestions");
        setSize(950, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                goBack();
            }
        });

        generateSuggestions();
        createInterface();
    }

    private void generateSuggestions() {
        AutoLayoutEngine engine = new AutoLayoutEngine(room);
        options = engine.generateLayouts(furniture);
    }

    private void createInterface() {
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(AppConfig.BACKGROUND);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Automatic Furniture Suggestions");
        title.setFont(AppConfig.TITLE_FONT);
        JLabel subtitle = new JLabel(
                loadedPlacements.isEmpty()
                ? "RoomLens has tested different furniture arrangements."
                : "A saved project was loaded. Continue to view its saved furniture positions.");

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        if (options.isEmpty()) {
            JLabel noResults = new JLabel(
                    "<html><center>No valid arrangement could be generated.<br><br>"
                    + "Try removing some furniture or selecting smaller furniture items.</center></html>",
                    SwingConstants.CENTER);
            noResults.setFont(AppConfig.HEADING_FONT);
            content.add(noResults, BorderLayout.CENTER);
        } else {
            optionCombo = new JComboBox<>();
            for (LayoutOption option : options) {
                optionCombo.addItem(option.getName());
            }
            optionCombo.addActionListener(e -> showSelectedOption());

            scoreLabel = new JLabel();
            scoreLabel.setFont(AppConfig.HEADING_FONT);
            scoreLabel.setForeground(AppConfig.PRIMARY);

            detailsArea = new JTextArea();
            detailsArea.setEditable(false);
            detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            detailsArea.setBackground(new Color(248, 249, 248));
            detailsArea.setBorder(new EmptyBorder(15, 15, 15, 15));

            content.add(new JLabel("Select a generated arrangement:"), BorderLayout.NORTH);
            JPanel resultPanel = new JPanel(new BorderLayout(10, 15));
            resultPanel.setOpaque(false);
            resultPanel.add(optionCombo, BorderLayout.NORTH);
            resultPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
            resultPanel.add(scoreLabel, BorderLayout.SOUTH);
            content.add(resultPanel, BorderLayout.CENTER);
            showSelectedOption();
        }

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        JButton backButton = new JButton("Back");
        JButton saveButton = new JButton("Save Project");
        JButton compareButton = new JButton("Compare Layouts");
        JButton continueButton = new JButton("Open Manual Layout Editor");
        JButton openingButton = new JButton("Set Door & Window Positions");

        backButton.addActionListener(e -> goBack());
        saveButton.addActionListener(e -> saveCurrentProject());
        openingButton.addActionListener(e -> {
            OpeningPositionScreen screen =
                    new OpeningPositionScreen(this, room);

            screen.setVisible(true);
        });
        compareButton.setEnabled(!options.isEmpty());
        compareButton.addActionListener(e -> {
            LayoutComparisonScreen screen = new LayoutComparisonScreen(
                    this, room, furniture, options);
            screen.setVisible(true);
        });
        continueButton.setEnabled(!options.isEmpty() || !loadedPlacements.isEmpty());
        continueButton.addActionListener(e -> openManualEditor());

        bottom.add(backButton);
        bottom.add(openingButton);
        bottom.add(saveButton);
        bottom.add(compareButton);
        bottom.add(continueButton);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);
        add(main);
    }

    private void showSelectedOption() {
        if (options == null || options.isEmpty() || optionCombo == null
                || detailsArea == null || scoreLabel == null) {
            return;
        }
        int index = optionCombo.getSelectedIndex();
        if (index < 0 || index >= options.size()) return;

        LayoutOption option = options.get(index);
        StringBuilder text = new StringBuilder();
        text.append("ARRANGEMENT DETAILS\n==============================\n\n");
        text.append(String.format("Room: %.1f x %.1f feet\n",
                room.getLength(), room.getWidth()));
        text.append(String.format("Floor Area: %.2f sq.ft\n\n", room.calculateArea()));
        text.append("FURNITURE POSITIONS\n------------------------------\n");
        int count = 1;
        for (Placement placement : option.getPlacements()) {
            text.append(count++).append(". ")
                    .append(placement.getFurniture().getName()).append("\n");
            text.append(String.format("   X: %.2f ft | Y: %.2f ft\n",
                    placement.getX(), placement.getY()));
            text.append(String.format("   Width: %.2f ft | Depth: %.2f ft\n",
                    placement.getWidth(), placement.getDepth()));
            text.append("   Rotated: ")
                    .append(placement.isRotated() ? "Yes" : "No")
                    .append("\n\n");
        }
        text.append("------------------------------\n");
        text.append(String.format("Total Furniture Area: %.2f sq.ft\n", option.getUsedArea()));
        text.append(String.format("Unused Floor Area: %.2f sq.ft\n",
                room.calculateArea() - option.getUsedArea()));
        detailsArea.setText(text.toString());
        scoreLabel.setText(String.format("Layout Score: %.1f / 100", option.getScore()));
    }

    private ArrayList<FurniturePlacement> getCurrentPlacements() {
        if (!loadedPlacements.isEmpty()) {
            return new ArrayList<>(loadedPlacements);
        }
        ArrayList<FurniturePlacement> result = new ArrayList<>();
        if (options == null || options.isEmpty()) return result;
        int index = optionCombo == null ? 0 : optionCombo.getSelectedIndex();
        if (index < 0 || index >= options.size()) index = 0;
        for (Placement p : options.get(index).getPlacements()) {
            Furniture original = p.getFurniture();
            Furniture copy = new Furniture(original.getId(), original.getName(),
                    original.getCategory(), original.getWidth(), original.getDepth(),
                    original.getPrice());
            copy.setQuantity(1);
            result.add(new FurniturePlacement(copy, p.getX(), p.getY(), p.isRotated()));
        }
        return result;
    }

    private void openManualEditor() {
        ArrayList<FurniturePlacement> placements = getCurrentPlacements();
        LayoutScreen screen = new LayoutScreen(this, room, furniture,
                placements.isEmpty() ? null : placements);
        screen.setVisible(true);
        setVisible(false);
    }

    private void saveCurrentProject() {
        String projectName = JOptionPane.showInputDialog(
                this, "Enter your project name:", "My RoomLens Project");
        if (projectName == null || projectName.trim().isEmpty()) return;

        ProjectData project = new ProjectData(projectName.trim(), room, furniture);
        project.setPlacements(getCurrentPlacements());

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save RoomLens Project");
        chooser.setSelectedFile(new File(projectName.trim() + ".json"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".json")) {
            file = new File(file.getAbsolutePath() + ".json");
        }
        try {
            ProjectStorage.saveProject(project, file.getAbsolutePath());
            JOptionPane.showMessageDialog(this,
                    "Project saved successfully!\n\n" + file.getAbsolutePath(),
                    "RoomLens", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to save project:\n" + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBack() {
        dispose();
        if (parent != null) parent.setVisible(true);
    }
}
