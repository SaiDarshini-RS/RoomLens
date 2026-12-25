package com.roomlensar.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.io.File;

import com.roomlensar.config.AppConfig;
import com.roomlensar.models.Room;

public class DimensionScreen extends JFrame {

    private final JFrame parent;
    private final File roomImage;

    private JTextField lengthField;
    private JTextField widthField;
    private JTextField heightField;

    private JTextField doorWidthField;
    private JTextField doorHeightField;

    private JTextField windowWidthField;
    private JTextField windowHeightField;

    private JLabel areaLabel;

    private Room room;

    public DimensionScreen(JFrame parent, File roomImage) {

        this.parent = parent;
        this.roomImage = roomImage;

        setTitle("RoomLens - Room Dimensions");
        setSize(850, 700);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(
            new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(
                        java.awt.event.WindowEvent e) {
                    goBack();
                }
            }
        );

        createInterface();
    }

    private void createInterface() {

        JPanel main = new JPanel(new BorderLayout(20, 20));

        main.setBackground(AppConfig.BACKGROUND);

        main.setBorder(
            new EmptyBorder(25, 35, 25, 35)
        );

        // Header
        JPanel header = new JPanel();

        header.setOpaque(false);

        header.setLayout(new BoxLayout(
            header, BoxLayout.Y_AXIS
        ));

        JLabel title = new JLabel(
            "Enter Room Dimensions"
        );

        title.setFont(AppConfig.TITLE_FONT);
        title.setForeground(AppConfig.TEXT);

        JLabel subtitle = new JLabel(
            "Provide accurate measurements for better furniture placement."
        );

        subtitle.setForeground(AppConfig.MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // Form
        JPanel form = new JPanel(new GridLayout(0, 2, 15, 15));

        form.setBackground(Color.WHITE);

        form.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 225)
                ),
                new EmptyBorder(25, 25, 25, 25)
            )
        );

        lengthField = new JTextField();
        widthField = new JTextField();
        heightField = new JTextField();

        doorWidthField = new JTextField();
        doorHeightField = new JTextField();

        windowWidthField = new JTextField();
        windowHeightField = new JTextField();

        addField(form, "Room Length (feet)", lengthField);
        addField(form, "Room Width (feet)", widthField);
        addField(form, "Room Height (feet)", heightField);

        addField(form, "Door Width (feet)", doorWidthField);
        addField(form, "Door Height (feet)", doorHeightField);

        addField(form, "Window Width (feet)", windowWidthField);
        addField(form, "Window Height (feet)", windowHeightField);

        // Area display
        areaLabel = new JLabel(
            "Floor Area: Not calculated"
        );

        areaLabel.setFont(AppConfig.HEADING_FONT);
        areaLabel.setForeground(AppConfig.PRIMARY);

        JPanel center = new JPanel(new BorderLayout(15, 15));

        center.setOpaque(false);

        center.add(form, BorderLayout.CENTER);
        center.add(areaLabel, BorderLayout.SOUTH);

        // Buttons
        JPanel bottom = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setOpaque(false);

        JButton backButton = new JButton("Back");

        JButton saveButton = new JButton(
            "Save Dimensions"
        );

        saveButton.setBackground(AppConfig.PRIMARY);
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);

        backButton.addActionListener(
            e -> goBack()
        );

        saveButton.addActionListener(
            e -> saveDimensions()
        );

        bottom.add(backButton);
        bottom.add(saveButton);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private void addField(
            JPanel panel,
            String label,
            JTextField field) {

        JLabel text = new JLabel(label);

        text.setFont(AppConfig.NORMAL_FONT);

        field.setFont(AppConfig.NORMAL_FONT);

        panel.add(text);
        panel.add(field);
    }

    private double parseRequired(
            JTextField field,
            String fieldName) {

        String value = field.getText().trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException(
                fieldName + " is required."
            );
        }

        double number = Double.parseDouble(value);

        if (!Double.isFinite(number) || number <= 0) {
            throw new IllegalArgumentException(
                fieldName + " must be greater than zero."
            );
        }

        return number;
    }

    private double parseOptional(
            JTextField field,
            String fieldName) {

        String value = field.getText().trim();

        if (value.isEmpty()) {
            return 0;
        }

        double number = Double.parseDouble(value);

        if (!Double.isFinite(number) || number <= 0) {
            throw new IllegalArgumentException(
                fieldName + " must be greater than zero."
            );
        }

        return number;
    }

    private void saveDimensions() {

        try {

            double length = parseRequired(
                lengthField, "Room length"
            );

            double width = parseRequired(
                widthField, "Room width"
            );

            double height = parseRequired(
                heightField, "Room height"
            );

            double doorWidth = parseOptional(
                doorWidthField, "Door width"
            );

            double doorHeight = parseOptional(
                doorHeightField, "Door height"
            );

            double windowWidth = parseOptional(
                windowWidthField, "Window width"
            );

            double windowHeight = parseOptional(
                windowHeightField, "Window height"
            );

            room = new Room(
                length,
                width,
                height,
                doorWidth,
                doorHeight,
                windowWidth,
                windowHeight,
                roomImage.getAbsolutePath()
            );

            double area = room.calculateArea();

            double volume = room.calculateVolume();

            areaLabel.setText(
                String.format(
                    "<html>Floor Area: %.2f sq.ft"
                    + "<br>Room Volume: %.2f cu.ft</html>",
                    area, volume
                )
            );

            
            JOptionPane.showMessageDialog(
                this,
                String.format(
                    "Room dimensions saved successfully!"
                    + "\n\nFloor Area: %.2f sq.ft"
                    + "\nRoom Volume: %.2f cu.ft",
                    area, volume
                ),
                "RoomLens",
                JOptionPane.INFORMATION_MESSAGE
            );

            // Open Furniture Catalog
            FurnitureCatalogScreen catalogScreen =
                    new FurnitureCatalogScreen(this, room);

            catalogScreen.setVisible(true);

            this.setVisible(false);


        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric measurements.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Validation Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void goBack() {

        dispose();

        if (parent != null) {
            parent.setVisible(true);
        }
    }

    public Room getRoom() {
        return room;
    }
}
