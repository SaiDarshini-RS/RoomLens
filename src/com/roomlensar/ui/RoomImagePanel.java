package com.roomlensar.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RoomImagePanel extends JPanel {

    private String imagePath;

    private JLabel imageLabel;
    private JLabel statusLabel;

    public RoomImagePanel(String imagePath) {

        this.imagePath = imagePath;

        setLayout(new BorderLayout(10, 10));

        setBackground(Color.WHITE);

        setBorder(
                new EmptyBorder(15, 15, 15, 15)
        );

        createInterface();

        loadRoomImage();
    }

    private void createInterface() {

        JLabel title = new JLabel("Room Photograph");

        title.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        imageLabel = new JLabel(
                "No room photograph available",
                SwingConstants.CENTER
        );

        imageLabel.setPreferredSize(
                new Dimension(450, 300)
        );

        imageLabel.setOpaque(true);

        imageLabel.setBackground(
                new Color(240, 240, 240)
        );

        statusLabel = new JLabel(
                "Image status: Checking..."
        );

        JButton changeButton =
                new JButton("Change Photograph");

        changeButton.addActionListener(
                e -> chooseNewImage()
        );

        JPanel bottom = new JPanel(
                new BorderLayout(10, 10)
        );

        bottom.setOpaque(false);

        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(changeButton, BorderLayout.EAST);

        add(title, BorderLayout.NORTH);
        add(imageLabel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void loadRoomImage() {

        if (imagePath == null || imagePath.trim().isEmpty()) {

            imageLabel.setIcon(null);

            imageLabel.setText(
                    "No room photograph saved"
            );

            statusLabel.setText(
                    "Image status: Not available"
            );

            return;
        }

        File file = new File(imagePath);

        if (!file.exists()) {

            imageLabel.setIcon(null);

            imageLabel.setText(
                    "Saved photograph not found"
            );

            statusLabel.setText(
                    "Image status: Missing"
            );

            return;
        }

        try {

            BufferedImage image =
                    ImageIO.read(file);

            if (image == null) {
                throw new IllegalArgumentException(
                        "Unsupported image format."
                );
            }

            Image scaled = image.getScaledInstance(
                    450,
                    300,
                    Image.SCALE_SMOOTH
            );

            imageLabel.setText("");

            imageLabel.setIcon(
                    new ImageIcon(scaled)
            );

            statusLabel.setText(
                    "Image status: Available"
            );

        } catch (Exception ex) {

            imageLabel.setIcon(null);

            imageLabel.setText(
                    "Unable to display photograph"
            );

            statusLabel.setText(
                    "Image status: Error"
            );
        }
    }

    private void chooseNewImage() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Select Room Photograph"
        );

        chooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "Image Files",
                        "jpg",
                        "jpeg",
                        "png",
                        "bmp"
                )
        );

        if (chooser.showOpenDialog(this) ==
                JFileChooser.APPROVE_OPTION) {

            File selected = chooser.getSelectedFile();

            imagePath = selected.getAbsolutePath();

            loadRoomImage();

            JOptionPane.showMessageDialog(
                    this,
                    "Room photograph updated in this preview."
                    + "\nSave the project to preserve the new path."
            );
        }
    }

    public String getImagePath() {
        return imagePath;
    }
}
