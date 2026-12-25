
package com.roomlensar.ui;

import com.roomlensar.config.AppConfig;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class UploadScreen extends JFrame {

    private final JFrame parent;

    private JLabel imagePreview;

    private JLabel imageStatus;

    private File selectedFile;

    public UploadScreen(JFrame parent) {

        this.parent = parent;

        setTitle("RoomLens - Upload Room");

        setSize(950, 650);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DO_NOTHING_ON_CLOSE
        );

        addWindowListener(
                new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(
                    java.awt.event.WindowEvent e) {

                goBack();
            }
        });

        createInterface();
    }

    private void createInterface() {

        JPanel main = new JPanel(
                new BorderLayout(20, 20)
        );

        main.setBackground(AppConfig.BACKGROUND);

        main.setBorder(
                new EmptyBorder(30, 40, 30, 40)
        );

        JPanel header = new JPanel();

        header.setOpaque(false);

        header.setLayout(new BoxLayout(
                header, BoxLayout.Y_AXIS
        ));

        JLabel title = new JLabel(
                "Upload Your Room Photo"
        );

        title.setFont(AppConfig.TITLE_FONT);

        JLabel subtitle = new JLabel(
                "Choose a clear photograph of your room."
        );

        header.add(title);

        header.add(Box.createVerticalStrut(8));

        header.add(subtitle);

        JPanel uploadPanel = new JPanel();

        uploadPanel.setBackground(Color.WHITE);

        uploadPanel.setLayout(new BoxLayout(
                uploadPanel, BoxLayout.Y_AXIS
        ));

        uploadPanel.setBorder(
                new EmptyBorder(25, 25, 25, 25)
        );

        imagePreview = new JLabel(
                "No room image selected",
                SwingConstants.CENTER
        );

        imagePreview.setPreferredSize(
                new Dimension(550, 300)
        );

        imagePreview.setMaximumSize(
                new Dimension(550, 300)
        );

        imagePreview.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        JButton uploadButton = new JButton(
                "Choose Room Image"
        );

        uploadButton.setBackground(AppConfig.PRIMARY);

        uploadButton.setForeground(Color.WHITE);

        uploadButton.addActionListener(
                e -> chooseImage()
        );

        imageStatus = new JLabel(
                "Supported formats: JPG, PNG, BMP, GIF"
        );

        imageStatus.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        JButton removeButton = new JButton(
                "Remove Image"
        );

        removeButton.addActionListener(
                e -> removeImage()
        );

        uploadPanel.add(Box.createVerticalGlue());

        uploadPanel.add(imagePreview);

        uploadPanel.add(Box.createVerticalStrut(20));

        uploadPanel.add(uploadButton);

        uploadPanel.add(Box.createVerticalStrut(10));

        uploadPanel.add(imageStatus);

        uploadPanel.add(Box.createVerticalStrut(10));

        uploadPanel.add(removeButton);

        uploadPanel.add(Box.createVerticalGlue());

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bottom.setOpaque(false);

        JButton backButton = new JButton("Back");

        JButton continueButton = new JButton(
                "Continue"
        );

        backButton.addActionListener(
                e -> goBack()
        );

        
        continueButton.addActionListener(e -> {

        if (selectedFile == null) {

                JOptionPane.showMessageDialog(
                this,
                "Please upload a room image first."
                );

        } else {

                DimensionScreen dimensionScreen =
                new DimensionScreen(this, selectedFile);

                dimensionScreen.setVisible(true);

                this.setVisible(false);
        }
        });


        bottom.add(backButton);

        bottom.add(continueButton);

        main.add(header, BorderLayout.NORTH);

        main.add(uploadPanel, BorderLayout.CENTER);

        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private void chooseImage() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Select Room Image"
        );

        chooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "Image Files",
                        "jpg", "jpeg", "png", "bmp", "gif"
                )
        );

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();

            try {

                BufferedImage image = ImageIO.read(file);

                if (image == null) {

                    throw new IllegalArgumentException(
                            "Invalid image file."
                    );
                }

                selectedFile = file;

                Image scaled = image.getScaledInstance(
                        550,
                        300,
                        Image.SCALE_SMOOTH
                );

                imagePreview.setText("");

                imagePreview.setIcon(
                        new ImageIcon(scaled)
                );

                imageStatus.setText(
                        "Selected: " + file.getName()
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not load image: " +
                        ex.getMessage()
                );
            }
        }
    }

    private void removeImage() {

        selectedFile = null;

        imagePreview.setIcon(null);

        imagePreview.setText(
                "No room image selected"
        );

        imageStatus.setText(
                "Supported formats: JPG, PNG, BMP, GIF"
        );
    }

    private void goBack() {

        dispose();

        if (parent != null) {
            parent.setVisible(true);
        }
    }
}
