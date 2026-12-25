package com.roomlensar.ui;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.FurniturePlacement;
import com.roomlensar.models.ProjectData;
import com.roomlensar.models.Room;
import com.roomlensar.storage.ProjectStorage;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Area;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LayoutScreen extends JFrame {

    private static final double WALKWAY_CLEARANCE_FT = 2.0;

    private final JFrame parent;
    private final Room room;

    private final ArrayList<PlacedItem> placedItems =
            new ArrayList<>();

    private FloorPlanPanel floorPlan;

    private DefaultListModel<String> listModel;
    private JList<String> furnitureList;

    private JLabel statusLabel;
    private JLabel roomInfoLabel;

    private static class PlacedItem {

        Furniture furniture;
        double x;
        double y;
        boolean rotated;

        PlacedItem(Furniture furniture, double x, double y) {
            this.furniture = furniture;
            this.x = x;
            this.y = y;
            this.rotated = false;
        }

        double getWidth() {
            return rotated
                    ? furniture.getDepth()
                    : furniture.getWidth();
        }

        double getDepth() {
            return rotated
                    ? furniture.getWidth()
                    : furniture.getDepth();
        }

        boolean isInside(Room room) {
            return x >= 0
                    && y >= 0
                    && x + getWidth() <= room.getLength()
                    && y + getDepth() <= room.getWidth();
        }
    }

    public LayoutScreen(
            JFrame parent,
            Room room,
            ArrayList<Furniture> furniture) {

        this(parent, room, furniture, null);
    }

    public LayoutScreen(
            JFrame parent,
            Room room,
            ArrayList<Furniture> furniture,
            ArrayList<FurniturePlacement> savedPlacements) {

        this.parent = parent;
        this.room = room;

        setTitle("RoomLens - Furniture Layout Planner");
        setSize(1150, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                goBack();
            }
        });

        if (savedPlacements != null && !savedPlacements.isEmpty()) {
            restoreSavedLayout(savedPlacements);
        } else {
            createInitialLayout(furniture);
        }

        createInterface();
        refreshFurnitureList();
    }

    // --------------------------------------------------
    // INITIAL FURNITURE PLACEMENT
    // --------------------------------------------------

    private void createInitialLayout(ArrayList<Furniture> furniture) {

        double x = 0.5;
        double y = 0.5;
        double rowDepth = 0;

        for (Furniture item : furniture) {

            for (int i = 0; i < item.getQuantity(); i++) {

                Furniture copy = new Furniture(
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        item.getWidth(),
                        item.getDepth(),
                        item.getPrice()
                );

                copy.setQuantity(1);

                double itemWidth = copy.getWidth();
                double itemDepth = copy.getDepth();

                if (x + itemWidth > room.getLength()) {
                    x = 0.5;
                    y += rowDepth + 0.5;
                    rowDepth = 0;
                }

                placedItems.add(new PlacedItem(copy, x, y));

                x += itemWidth + 0.5;
                rowDepth = Math.max(rowDepth, itemDepth);
            }
        }
    }

    // --------------------------------------------------
    // RESTORE SAVED LAYOUT
    // --------------------------------------------------

    private void restoreSavedLayout(
            ArrayList<FurniturePlacement> savedPlacements) {

        placedItems.clear();

        for (FurniturePlacement placement : savedPlacements) {

            if (placement == null || placement.getFurniture() == null) {
                continue;
            }

            Furniture savedFurniture = placement.getFurniture();

            Furniture copy = new Furniture(
                    savedFurniture.getId(),
                    savedFurniture.getName(),
                    savedFurniture.getCategory(),
                    savedFurniture.getWidth(),
                    savedFurniture.getDepth(),
                    savedFurniture.getPrice()
            );

            copy.setQuantity(1);

            PlacedItem item = new PlacedItem(
                    copy,
                    placement.getX(),
                    placement.getY()
            );

            item.rotated = placement.isRotated();

            placedItems.add(item);
        }
    }

    // --------------------------------------------------
    // MODERN USER INTERFACE
    // --------------------------------------------------

    private void createInterface() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(new Color(243, 246, 250));
        main.setBorder(new EmptyBorder(22, 25, 20, 25));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(new BoxLayout(
                headerText, BoxLayout.Y_AXIS
        ));

        JLabel title = new JLabel("Furniture Layout Planner");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(new Color(30, 45, 65));

        roomInfoLabel = new JLabel(String.format(
                "Room: %.1f ft × %.1f ft | Area: %.1f sq.ft",
                room.getLength(),
                room.getWidth(),
                room.calculateArea()
        ));

        roomInfoLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        roomInfoLabel.setForeground(
                new Color(110, 120, 135)
        );

        headerText.add(title);
        headerText.add(Box.createVerticalStrut(7));
        headerText.add(roomInfoLabel);

        JLabel brand = new JLabel("ROOMLENS");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        brand.setForeground(new Color(55, 115, 210));

        header.add(headerText, BorderLayout.WEST);
        header.add(brand, BorderLayout.EAST);

        // FLOOR PLAN

        floorPlan = new FloorPlanPanel();
        floorPlan.setBackground(Color.WHITE);

        floorPlan.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 226, 235)
                        ),
                        new EmptyBorder(10, 10, 10, 10)
                )
        );

        // FURNITURE SIDE PANEL

        JPanel sidePanel = new JPanel(
                new BorderLayout(10, 12)
        );

        sidePanel.setBackground(Color.WHITE);
        sidePanel.setPreferredSize(new Dimension(270, 500));

        sidePanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 238)
                        ),
                        new EmptyBorder(18, 15, 18, 15)
                )
        );

        JLabel listTitle = new JLabel("Room Furniture");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        listTitle.setForeground(new Color(35, 48, 65));

        listModel = new DefaultListModel<>();
        furnitureList = new JList<>(listModel);

        furnitureList.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        furnitureList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        furnitureList.setFixedCellHeight(38);

        furnitureList.setSelectionBackground(
                new Color(220, 235, 255)
        );

        furnitureList.setSelectionForeground(
                new Color(35, 85, 160)
        );

        furnitureList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                floorPlan.repaint();
            }
        });

        JScrollPane scrollPane = new JScrollPane(furnitureList);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 233, 239)
                )
        );

        JLabel helpLabel = new JLabel(
                "<html><div style='width:210px;'>"
                + "Select an item to rotate or remove it. "
                + "Drag furniture inside the room to reposition it."
                + "</div></html>"
        );

        helpLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        helpLabel.setForeground(
                new Color(115, 125, 140)
        );

        sidePanel.add(listTitle, BorderLayout.NORTH);
        sidePanel.add(scrollPane, BorderLayout.CENTER);
        sidePanel.add(helpLabel, BorderLayout.SOUTH);

        // CENTER PANEL

        JPanel center = new JPanel(new BorderLayout(15, 0));
        center.setOpaque(false);

        center.add(floorPlan, BorderLayout.CENTER);
        center.add(sidePanel, BorderLayout.EAST);

        // TOOLBAR

        JPanel toolbar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 9, 10)
        );

        toolbar.setBackground(Color.WHITE);

        toolbar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 238)
                        ),
                        new EmptyBorder(5, 8, 5, 8)
                )
        );

        JButton rotateButton = createToolbarButton(
                "Rotate 90°",
                new Color(75, 115, 180)
        );

        JButton removeButton = createToolbarButton(
                "Remove",
                new Color(205, 85, 85)
        );

        JButton checkButton = createToolbarButton(
                "Check Layout",
                new Color(80, 140, 115)
        );

        JButton backButton = createToolbarButton(
                "Back",
                new Color(115, 125, 140)
        );

        JButton saveButton = createToolbarButton(
                "Save Project",
                new Color(105, 100, 175)
        );

        JButton nextButton = createToolbarButton(
                "Continue",
                new Color(40, 125, 195)
        );

        rotateButton.addActionListener(e -> rotateFurniture());
        removeButton.addActionListener(e -> removeFurniture());
        checkButton.addActionListener(e -> checkLayout());
        backButton.addActionListener(e -> goBack());
        saveButton.addActionListener(e -> saveCurrentProject());
        nextButton.addActionListener(e -> checkBeforeContinue());

        toolbar.add(rotateButton);
        toolbar.add(removeButton);
        toolbar.add(checkButton);
        toolbar.add(backButton);
        toolbar.add(saveButton);
        toolbar.add(nextButton);

        // STATUS

        statusLabel = new JLabel(
                "Ready — Drag furniture to arrange your room."
        );

        statusLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        statusLabel.setForeground(
                new Color(80, 95, 115)
        );

        statusLabel.setBorder(
                new EmptyBorder(10, 8, 5, 5)
        );

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        bottom.add(toolbar, BorderLayout.NORTH);
        bottom.add(statusLabel, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private JButton createToolbarButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(new Dimension(125, 38));

        return button;
    }

    // --------------------------------------------------
    // FURNITURE LIST
    // --------------------------------------------------

    private void refreshFurnitureList() {

        listModel.clear();

        for (int i = 0; i < placedItems.size(); i++) {

            PlacedItem item = placedItems.get(i);

            listModel.addElement(
                    (i + 1) + ". "
                    + item.furniture.getName()
                    + (item.rotated ? " (Rotated)" : "")
            );
        }

        floorPlan.repaint();
    }

    private int getSelectedIndex() {
        return furnitureList.getSelectedIndex();
    }

    // --------------------------------------------------
    // ROTATE FURNITURE
    // --------------------------------------------------

    private void rotateFurniture() {

        int index = getSelectedIndex();

        if (index < 0) {
            showMessage("Select furniture to rotate.");
            return;
        }

        PlacedItem item = placedItems.get(index);

        item.rotated = !item.rotated;

        refreshFurnitureList();
        furnitureList.setSelectedIndex(index);

        checkLayout();
    }

    // --------------------------------------------------
    // REMOVE FURNITURE
    // --------------------------------------------------

    private void removeFurniture() {

        int index = getSelectedIndex();

        if (index < 0) {
            showMessage("Select furniture to remove.");
            return;
        }

        placedItems.remove(index);

        refreshFurnitureList();

        statusLabel.setText(
                "Furniture removed successfully."
        );

        statusLabel.setForeground(
                new Color(30, 130, 75)
        );
    }

    // --------------------------------------------------
    // LAYOUT VALIDATION
    // --------------------------------------------------

    private void checkLayout() {

        ArrayList<String> problems = new ArrayList<>();

        for (int i = 0; i < placedItems.size(); i++) {

            PlacedItem first = placedItems.get(i);

            if (!first.isInside(room)) {
                problems.add(
                        first.furniture.getName()
                        + " is outside the room boundary."
                );
            }

            if (blocksOpening(first, true)) {
                problems.add(
                        first.furniture.getName()
                        + " blocks the door clearance."
                );
            }

            if (blocksOpening(first, false)) {
                problems.add(
                        first.furniture.getName()
                        + " blocks the window clearance."
                );
            }

            if (isWalkwayBlocker(first)) {
                problems.add(
                        first.furniture.getName()
                        + " blocks an important 2 ft walkway."
                );
            }

            for (int j = i + 1;
                    j < placedItems.size(); j++) {

                PlacedItem second = placedItems.get(j);

                if (overlaps(first, second)) {
                    problems.add(
                            first.furniture.getName()
                            + " overlaps "
                            + second.furniture.getName()
                    );
                }
            }
        }

        if (problems.isEmpty()) {

            statusLabel.setText(
                    "Layout valid! No overlaps or clearance issues."
            );

            statusLabel.setForeground(
                    new Color(30, 130, 75)
            );

        } else {

            statusLabel.setText(
                    problems.size()
                    + " layout issue(s) detected."
            );

            statusLabel.setForeground(Color.RED);
        }

        floorPlan.repaint();
    }

    private boolean overlaps(PlacedItem a, PlacedItem b) {

        return a.x < b.x + b.getWidth()
                && a.x + a.getWidth() > b.x
                && a.y < b.y + b.getDepth()
                && a.y + a.getDepth() > b.y;
    }

    // --------------------------------------------------
    // DOOR AND WINDOW CLEARANCE
    // --------------------------------------------------

    private boolean blocksOpening(PlacedItem item, boolean door) {

        double openingWidth = door
                ? room.getDoorWidth()
                : room.getWindowWidth();

        double offset = door
                ? room.getDoorOffset()
                : room.getWindowOffset();

        String wall = door
                ? room.getDoorWall()
                : room.getWindowWall();

        double clearanceDepth = door ? 1.5 : 1.0;

        if (openingWidth <= 0 || wall == null) {
            return false;
        }

        double x;
        double y;
        double width;
        double depth;

        switch (wall.toLowerCase()) {

            case "top":
                x = offset;
                y = 0;
                width = openingWidth;
                depth = Math.min(clearanceDepth, room.getWidth());
                break;

            case "bottom":
                x = offset;
                width = openingWidth;
                depth = Math.min(clearanceDepth, room.getWidth());
                y = room.getWidth() - depth;
                break;

            case "left":
                x = 0;
                y = offset;
                width = Math.min(clearanceDepth, room.getLength());
                depth = openingWidth;
                break;

            case "right":
                width = Math.min(clearanceDepth, room.getLength());
                x = room.getLength() - width;
                y = offset;
                depth = openingWidth;
                break;

            default:
                return false;
        }

        Rectangle2D clearanceArea = new Rectangle2D.Double(
                x, y, width, depth
        );

        Rectangle2D furnitureArea = new Rectangle2D.Double(
                item.x,
                item.y,
                item.getWidth(),
                item.getDepth()
        );

        return clearanceArea.intersects(furnitureArea);
    }

    // --------------------------------------------------
    // WALKWAY CLEARANCE
    // --------------------------------------------------

    private Point2D.Double getDoorCenter() {

        double doorWidth = room.getDoorWidth();
        double offset = room.getDoorOffset();
        String wall = room.getDoorWall();

        if (doorWidth <= 0 || wall == null) {
            return null;
        }

        switch (wall.toLowerCase()) {

            case "top":
                return new Point2D.Double(
                        offset + doorWidth / 2.0,
                        0
                );

            case "bottom":
                return new Point2D.Double(
                        offset + doorWidth / 2.0,
                        room.getWidth()
                );

            case "left":
                return new Point2D.Double(
                        0,
                        offset + doorWidth / 2.0
                );

            case "right":
                return new Point2D.Double(
                        room.getLength(),
                        offset + doorWidth / 2.0
                );

            default:
                return null;
        }
    }

    private boolean isWalkwayBlocker(PlacedItem candidate) {

        Point2D.Double door = getDoorCenter();

        if (door == null) {
            return false;
        }

        // Door to bed and wardrobe routes.

        for (PlacedItem destination : placedItems) {

            if (destination == candidate) {
                continue;
            }

            String description = (
                    destination.furniture.getCategory()
                    + " "
                    + destination.furniture.getName()
            ).toLowerCase();

            boolean bed = description.contains("bed");
            boolean wardrobe = description.contains("wardrobe");

            if (bed || wardrobe) {

                double targetX =
                        destination.x + destination.getWidth() / 2.0;

                double targetY =
                        destination.y + destination.getDepth() / 2.0;

                if (routeIntersectsFurniture(
                        door.x,
                        door.y,
                        targetX,
                        targetY,
                        candidate)) {

                    return true;
                }
            }
        }

        // Main access route toward the opposite wall.

        double exitX;
        double exitY;

        String wall = room.getDoorWall() == null
                ? ""
                : room.getDoorWall().toLowerCase();

        switch (wall) {

            case "top":
                exitX = room.getLength() / 2.0;
                exitY = room.getWidth();
                break;

            case "bottom":
                exitX = room.getLength() / 2.0;
                exitY = 0;
                break;

            case "left":
                exitX = room.getLength();
                exitY = room.getWidth() / 2.0;
                break;

            case "right":
                exitX = 0;
                exitY = room.getWidth() / 2.0;
                break;

            default:
                return false;
        }

        return routeIntersectsFurniture(
                door.x,
                door.y,
                exitX,
                exitY,
                candidate
        );
    }

    private boolean routeIntersectsFurniture(
            double startX,
            double startY,
            double endX,
            double endY,
            PlacedItem candidate) {

        Shape corridor = new BasicStroke(
                (float) WALKWAY_CLEARANCE_FT,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ).createStrokedShape(
                new Line2D.Double(
                        startX,
                        startY,
                        endX,
                        endY
                )
        );

        Area intersection = new Area(corridor);

        intersection.intersect(
                new Area(
                        new Rectangle2D.Double(
                                candidate.x,
                                candidate.y,
                                candidate.getWidth(),
                                candidate.getDepth()
                        )
                )
        );

        return !intersection.isEmpty();
    }

    // --------------------------------------------------
    // OVERLAP HIGHLIGHT
    // --------------------------------------------------

    private boolean isOverlapping(int index) {

        PlacedItem current = placedItems.get(index);

        for (int i = 0; i < placedItems.size(); i++) {

            if (i == index) {
                continue;
            }

            if (overlaps(current, placedItems.get(i))) {
                return true;
            }
        }

        return false;
    }

    // --------------------------------------------------
    // CONTINUE TO COST ESTIMATION
    // --------------------------------------------------

    private void checkBeforeContinue() {

        boolean valid = true;

        for (int i = 0; i < placedItems.size(); i++) {

            PlacedItem item = placedItems.get(i);

            if (!item.isInside(room)
                    || blocksOpening(item, true)
                    || blocksOpening(item, false)
                    || isWalkwayBlocker(item)) {

                valid = false;
                break;
            }

            for (int j = i + 1;
                    j < placedItems.size(); j++) {

                if (overlaps(item, placedItems.get(j))) {
                    valid = false;
                    break;
                }
            }

            if (!valid) {
                break;
            }
        }

        if (!valid) {

            JOptionPane.showMessageDialog(
                    this,
                    "Your layout has overlaps, furniture outside the room, "
                    + "or furniture blocking a door/window/walkway clearance.\n"
                    + "Please correct these issues before continuing.",
                    "Layout Issues",
                    JOptionPane.WARNING_MESSAGE
            );

            checkLayout();
            return;
        }

        CostEstimationScreen costScreen =
                new CostEstimationScreen(
                        this,
                        room,
                        getSavedPlacements()
                );

        costScreen.setVisible(true);
        setVisible(false);
    }

    // --------------------------------------------------
    // GET SAVED PLACEMENTS
    // --------------------------------------------------

    public ArrayList<FurniturePlacement> getSavedPlacements() {

        ArrayList<FurniturePlacement> savedPlacements =
                new ArrayList<>();

        for (PlacedItem item : placedItems) {

            Furniture furnitureCopy = new Furniture(
                    item.furniture.getId(),
                    item.furniture.getName(),
                    item.furniture.getCategory(),
                    item.furniture.getWidth(),
                    item.furniture.getDepth(),
                    item.furniture.getPrice()
            );

            furnitureCopy.setQuantity(1);

            savedPlacements.add(
                    new FurniturePlacement(
                            furnitureCopy,
                            item.x,
                            item.y,
                            item.rotated
                    )
            );
        }

        return savedPlacements;
    }

    // --------------------------------------------------
    // SAVE PROJECT
    // --------------------------------------------------

    private void saveCurrentProject() {

        String projectName = JOptionPane.showInputDialog(
                this,
                "Enter your project name:",
                "My RoomLens Project"
        );

        if (projectName == null || projectName.trim().isEmpty()) {
            return;
        }

        ProjectData project = new ProjectData(
                projectName.trim(),
                room,
                getFurnitureSummary()
        );

        project.setPlacements(getSavedPlacements());

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save RoomLens Project");

        chooser.setSelectedFile(
                new File(projectName.trim() + ".json")
        );

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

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
                    "Project saved with current furniture positions!\n\n"
                    + file.getAbsolutePath(),
                    "RoomLens",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save project:\n" + ex.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private ArrayList<Furniture> getFurnitureSummary() {

        ArrayList<Furniture> summary = new ArrayList<>();

        for (PlacedItem item : placedItems) {

            Furniture copy = new Furniture(
                    item.furniture.getId(),
                    item.furniture.getName(),
                    item.furniture.getCategory(),
                    item.furniture.getWidth(),
                    item.furniture.getDepth(),
                    item.furniture.getPrice()
            );

            copy.setQuantity(1);
            summary.add(copy);
        }

        return summary;
    }

    // --------------------------------------------------
    // MESSAGES AND NAVIGATION
    // --------------------------------------------------

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(this, message);
    }

    private void goBack() {

        dispose();

        if (parent != null) {
            parent.setVisible(true);
        }
    }

    // --------------------------------------------------
    // INTERACTIVE FLOOR PLAN
    // --------------------------------------------------

    private class FloorPlanPanel extends JPanel {

        private double scale;

        private int offsetX;
        private int offsetY;

        private int draggedIndex = -1;

        private double dragOffsetX;
        private double dragOffsetY;

        FloorPlanPanel() {

            setPreferredSize(new Dimension(700, 500));
            setBackground(Color.WHITE);

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    int index = findFurnitureAt(
                            e.getX(),
                            e.getY()
                    );

                    if (index >= 0) {

                        draggedIndex = index;

                        furnitureList.setSelectedIndex(index);

                        PlacedItem item = placedItems.get(index);

                        dragOffsetX =
                                (e.getX() - offsetX) / scale - item.x;

                        dragOffsetY =
                                (e.getY() - offsetY) / scale - item.y;
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {

                    if (draggedIndex >= 0) {

                        checkLayout();

                        draggedIndex = -1;
                    }
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {

                @Override
                public void mouseDragged(MouseEvent e) {

                    if (draggedIndex >= 0) {

                        PlacedItem item =
                                placedItems.get(draggedIndex);

                        item.x =
                                (e.getX() - offsetX) / scale
                                - dragOffsetX;

                        item.y =
                                (e.getY() - offsetY) / scale
                                - dragOffsetY;

                        repaint();
                    }
                }
            });
        }

        // Find furniture clicked by the user.

        private int findFurnitureAt(int px, int py) {

            for (int i = placedItems.size() - 1;
                    i >= 0; i--) {

                PlacedItem item = placedItems.get(i);

                Rectangle2D rect = new Rectangle2D.Double(
                        offsetX + item.x * scale,
                        offsetY + item.y * scale,
                        item.getWidth() * scale,
                        item.getDepth() * scale
                );

                if (rect.contains(px, py)) {
                    return i;
                }
            }

            return -1;
        }

        // Draw room and furniture.

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int padding = 45;

            scale = Math.min(
                    (getWidth() - 2.0 * padding)
                            / room.getLength(),

                    (getHeight() - 2.0 * padding)
                            / room.getWidth()
            );

            offsetX = (int) (
                    (getWidth()
                    - room.getLength() * scale) / 2
            );

            offsetY = (int) (
                    (getHeight()
                    - room.getWidth() * scale) / 2
            );

            int roomWidth = (int) (
                    room.getLength() * scale
            );

            int roomHeight = (int) (
                    room.getWidth() * scale
            );

            // ROOM FLOOR

            g2.setColor(new Color(239, 242, 246));

            g2.fillRect(
                    offsetX,
                    offsetY,
                    roomWidth,
                    roomHeight
            );

            // GRID

            g2.setColor(new Color(215, 222, 232));

            for (int x = 0; x <= roomWidth; x += 25) {

                g2.drawLine(
                        offsetX + x,
                        offsetY,
                        offsetX + x,
                        offsetY + roomHeight
                );
            }

            for (int y = 0; y <= roomHeight; y += 25) {

                g2.drawLine(
                        offsetX,
                        offsetY + y,
                        offsetX + roomWidth,
                        offsetY + y
                );
            }

            // ROOM BOUNDARY

            g2.setColor(new Color(55, 115, 210));
            g2.setStroke(new BasicStroke(4));

            g2.drawRect(
                    offsetX,
                    offsetY,
                    roomWidth,
                    roomHeight
            );

            // DIMENSIONS

            g2.setColor(new Color(40, 55, 75));

            g2.setFont(
                    new Font("Segoe UI", Font.BOLD, 13)
            );

            g2.drawString(
                    room.getLength() + " ft",
                    offsetX + roomWidth / 2 - 15,
                    offsetY - 12
            );

            g2.drawString(
                    room.getWidth() + " ft",
                    offsetX - 38,
                    offsetY + roomHeight / 2
            );

            // DOOR AND WINDOW MARKERS

            drawOpeningMarker(g2, true);
            drawOpeningMarker(g2, false);

            // FURNITURE

            for (int i = 0; i < placedItems.size(); i++) {

                PlacedItem item = placedItems.get(i);

                int x = (int) (
                        offsetX + item.x * scale
                );

                int y = (int) (
                        offsetY + item.y * scale
                );

                int width = (int) (
                        item.getWidth() * scale
                );

                int height = (int) (
                        item.getDepth() * scale
                );

                boolean outside = !item.isInside(room);
                boolean overlapping = isOverlapping(i);
                boolean doorBlocked = blocksOpening(item, true);
                boolean windowBlocked = blocksOpening(item, false);

                boolean openingBlocked =
                        doorBlocked || windowBlocked;

                boolean walkwayBlocked =
                        isWalkwayBlocker(item);

                boolean selected =
                        furnitureList.getSelectedIndex() == i;

                if (outside) {

                    g2.setColor(new Color(235, 120, 120));

                } else if (overlapping) {

                    g2.setColor(new Color(255, 170, 80));

                } else if (openingBlocked) {

                    g2.setColor(new Color(190, 130, 220));

                } else if (walkwayBlocked) {

                    g2.setColor(new Color(245, 205, 90));

                } else {

                    g2.setColor(new Color(130, 175, 150));
                }

                g2.fillRoundRect(
                        x,
                        y,
                        width,
                        height,
                        10,
                        10
                );

                g2.setColor(
                        selected
                        ? new Color(30, 100, 220)
                        : new Color(50, 75, 60)
                );

                g2.setStroke(
                        new BasicStroke(selected ? 3 : 1)
                );

                g2.drawRoundRect(
                        x,
                        y,
                        width,
                        height,
                        10,
                        10
                );

                g2.setFont(
                        new Font("Segoe UI", Font.BOLD, 10)
                );

                g2.setColor(new Color(35, 50, 45));

                g2.drawString(
                        item.furniture.getName(),
                        x + 4,
                        y + Math.min(height / 2 + 4, 18)
                );

                // VALIDATION LABELS

                if (outside) {

                    g2.setColor(Color.RED);

                    g2.drawString(
                            "OUTSIDE",
                            x + 4,
                            y + height - 4
                    );

                } else if (overlapping) {

                    g2.setColor(new Color(180, 80, 0));

                    g2.drawString(
                            "OVERLAP",
                            x + 4,
                            y + height - 4
                    );

                } else if (openingBlocked) {

                    g2.setColor(new Color(110, 40, 150));

                    String blockedLabel = doorBlocked
                            ? "DOOR BLOCKED"
                            : "WINDOW BLOCKED";

                    g2.drawString(
                            blockedLabel,
                            x + 4,
                            y + height - 4
                    );

                } else if (walkwayBlocked) {

                    g2.setColor(new Color(150, 105, 0));

                    g2.drawString(
                            "WALKWAY BLOCKED",
                            x + 4,
                            y + height - 4
                    );
                }
            }

            g2.dispose();
        }

        // Draw configured door and window positions.

        private void drawOpeningMarker(
                Graphics2D g2,
                boolean door) {

            double openingWidth = door
                    ? room.getDoorWidth()
                    : room.getWindowWidth();

            double offset = door
                    ? room.getDoorOffset()
                    : room.getWindowOffset();

            String wall = door
                    ? room.getDoorWall()
                    : room.getWindowWall();

            if (openingWidth <= 0 || wall == null) {
                return;
            }

            int markerWidth = (int) (openingWidth * scale);
            int markerOffset = (int) (offset * scale);

            g2.setStroke(new BasicStroke(6));

            g2.setColor(
                    door
                    ? new Color(40, 160, 90)
                    : new Color(45, 145, 210)
            );

            switch (wall.toLowerCase()) {

                case "top":

                    g2.drawLine(
                            offsetX + markerOffset,
                            offsetY,
                            offsetX + markerOffset + markerWidth,
                            offsetY
                    );

                    break;

                case "bottom":

                    g2.drawLine(
                            offsetX + markerOffset,
                            offsetY + (int) (room.getWidth() * scale),
                            offsetX + markerOffset + markerWidth,
                            offsetY + (int) (room.getWidth() * scale)
                    );

                    break;

                case "left":

                    g2.drawLine(
                            offsetX,
                            offsetY + markerOffset,
                            offsetX,
                            offsetY + markerOffset + markerWidth
                    );

                    break;

                case "right":

                    g2.drawLine(
                            offsetX + (int) (room.getLength() * scale),
                            offsetY + markerOffset,
                            offsetX + (int) (room.getLength() * scale),
                            offsetY + markerOffset + markerWidth
                    );

                    break;
            }

            g2.setStroke(new BasicStroke(1));
        }
    }
}
