
package com.roomlensar.ui;

import com.roomlensar.models.Room;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class OpeningPositionScreen extends JFrame {

    private final Room room;

    private String selectedOpening = "Door";
    private String selectedWall = "Bottom";

    private final JLabel statusLabel = new JLabel(
            "Select Door, then click a room wall.");

    private final JSpinner offsetSpinner =
            new JSpinner(new SpinnerNumberModel(0.0, 0.0, 1000.0, 0.5));

    private final RoomPanel roomPanel = new RoomPanel();

    public OpeningPositionScreen(JFrame parent, Room room) {

        this.room = room;

        setTitle("RoomLens - Door and Window Position");
        setSize(850, 650);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildUI();
    }

    private void buildUI() {

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("Select Door and Window Positions");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        JPanel top = new JPanel(new BorderLayout());
        top.add(heading, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton doorButton = new JButton("Select Door");
        JButton windowButton = new JButton("Select Window");

        doorButton.addActionListener(e -> {
            selectedOpening = "Door";
            selectedWall = room.getDoorWall();
            offsetSpinner.setValue(room.getDoorOffset());
            updateStatus();
            roomPanel.repaint();
        });

        windowButton.addActionListener(e -> {
            selectedOpening = "Window";
            selectedWall = room.getWindowWall();
            offsetSpinner.setValue(room.getWindowOffset());
            updateStatus();
            roomPanel.repaint();
        });

        controls.add(doorButton);
        controls.add(windowButton);

        controls.add(new JLabel("Position along wall (feet):"));
        controls.add(offsetSpinner);

        JButton applyButton = new JButton("Apply Position");
        applyButton.addActionListener(e -> applyPosition());

        controls.add(applyButton);

        top.add(controls, BorderLayout.SOUTH);

        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton saveButton = new JButton("Save Positions");
        saveButton.addActionListener(e -> savePositions());

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(saveButton, BorderLayout.EAST);

        main.add(top, BorderLayout.NORTH);
        main.add(roomPanel, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private void applyPosition() {

        double offset = ((Number) offsetSpinner.getValue()).doubleValue();

        double wallLength = getSelectedWallLength();

        double openingWidth = selectedOpening.equals("Door")
                ? room.getDoorWidth()
                : room.getWindowWidth();

        if (openingWidth <= 0) {
            JOptionPane.showMessageDialog(this,
                    selectedOpening + " width must be greater than zero.");
            return;
        }

        if (offset < 0 || offset + openingWidth > wallLength) {
            JOptionPane.showMessageDialog(this,
                    "Opening does not fit on the selected wall.\n"
                            + "Maximum starting offset: "
                            + Math.max(0, wallLength - openingWidth)
                            + " feet.");
            return;
        }

        if (selectedOpening.equals("Door")) {
            room.setDoorPosition(selectedWall, offset);
        } else {
            room.setWindowPosition(selectedWall, offset);
        }

        statusLabel.setText(selectedOpening + " saved on "
                + selectedWall + " wall at " + offset + " feet.");

        roomPanel.repaint();
    }

    private double getSelectedWallLength() {

        if ("Top".equals(selectedWall) || "Bottom".equals(selectedWall)) {
            return room.getLength();
        }

        return room.getWidth();
    }

    private void updateStatus() {

        statusLabel.setText("Selected: " + selectedOpening
                + ". Current wall: " + selectedWall
                + ". Click another wall to change it.");
    }

    private void savePositions() {

        JOptionPane.showMessageDialog(this,
                "Door: " + room.getDoorWall()
                        + " wall, offset " + room.getDoorOffset() + " ft\n"
                        + "Window: " + room.getWindowWall()
                        + " wall, offset " + room.getWindowOffset() + " ft\n\n"
                        + "Positions updated in the Room object.");

        dispose();
    }

    private class RoomPanel extends JPanel {

        private Rectangle roomBounds;

        RoomPanel() {

            setBackground(Color.WHITE);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {

                    if (roomBounds == null) {
                        return;
                    }

                    int x = e.getX();
                    int y = e.getY();

                    int left = roomBounds.x;
                    int right = roomBounds.x + roomBounds.width;
                    int top = roomBounds.y;
                    int bottom = roomBounds.y + roomBounds.height;

                    int tolerance = 25;

                    if (Math.abs(y - top) <= tolerance
                            && x >= left && x <= right) {
                        selectedWall = "Top";
                    } else if (Math.abs(y - bottom) <= tolerance
                            && x >= left && x <= right) {
                        selectedWall = "Bottom";
                    } else if (Math.abs(x - left) <= tolerance
                            && y >= top && y <= bottom) {
                        selectedWall = "Left";
                    } else if (Math.abs(x - right) <= tolerance
                            && y >= top && y <= bottom) {
                        selectedWall = "Right";
                    } else {
                        return;
                    }

                    updateStatus();
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int panelWidth = getWidth();
            int panelHeight = getHeight();

            double scale = Math.min(
                    (panelWidth - 180) / room.getLength(),
                    (panelHeight - 150) / room.getWidth());

            int roomWidth = (int) (room.getLength() * scale);
            int roomHeight = (int) (room.getWidth() * scale);

            int x = (panelWidth - roomWidth) / 2;
            int y = (panelHeight - roomHeight) / 2;

            roomBounds = new Rectangle(x, y, roomWidth, roomHeight);

            g2.setColor(new Color(245, 245, 245));
            g2.fillRect(x, y, roomWidth, roomHeight);

            g2.setStroke(new BasicStroke(6));
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x, y, roomWidth, roomHeight);

            drawOpening(g2, "Top", x, y, roomWidth, roomHeight, scale);
            drawOpening(g2, "Bottom", x, y, roomWidth, roomHeight, scale);
            drawOpening(g2, "Left", x, y, roomWidth, roomHeight, scale);
            drawOpening(g2, "Right", x, y, roomWidth, roomHeight, scale);

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 14));

            g2.drawString("TOP", x + roomWidth / 2 - 15, y - 18);
            g2.drawString("BOTTOM", x + roomWidth / 2 - 30,
                    y + roomHeight + 25);
            g2.drawString("LEFT", x - 55, y + roomHeight / 2);
            g2.drawString("RIGHT", x + roomWidth + 15,
                    y + roomHeight / 2);

            g2.drawString("Length: " + room.getLength() + " ft",
                    x + roomWidth / 2 - 45, y + roomHeight / 2 - 10);

            g2.drawString("Width: " + room.getWidth() + " ft",
                    x + roomWidth / 2 - 40, y + roomHeight / 2 + 15);

            g2.dispose();
        }

        private void drawOpening(Graphics2D g2, String wall,
                                 int x, int y,
                                 int roomWidth, int roomHeight,
                                 double scale) {

            boolean isDoor = selectedOpening.equals("Door");

            String storedWall = isDoor
                    ? room.getDoorWall()
                    : room.getWindowWall();

            double offset = isDoor
                    ? room.getDoorOffset()
                    : room.getWindowOffset();

            double openingWidth = isDoor
                    ? room.getDoorWidth()
                    : room.getWindowWidth();

            if (!wall.equals(storedWall) || openingWidth <= 0) {
                return;
            }

            int start = (int) (offset * scale);
            int size = (int) (openingWidth * scale);

            g2.setStroke(new BasicStroke(10));

            if (isDoor) {
                g2.setColor(new Color(40, 130, 220));
            } else {
                g2.setColor(new Color(30, 170, 190));
            }

            if ("Top".equals(wall)) {
                g2.drawLine(x + start, y, x + start + size, y);
            } else if ("Bottom".equals(wall)) {
                g2.drawLine(x + start, y + roomHeight,
                        x + start + size, y + roomHeight);
            } else if ("Left".equals(wall)) {
                g2.drawLine(x, y + start, x, y + start + size);
            } else if ("Right".equals(wall)) {
                g2.drawLine(x + roomWidth, y + start,
                        x + roomWidth, y + start + size);
            }
        }
    }
}

