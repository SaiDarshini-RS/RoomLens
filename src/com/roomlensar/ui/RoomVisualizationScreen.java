package com.roomlensar.ui;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.FurniturePlacement;
import com.roomlensar.models.Room;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RoomVisualizationScreen extends JFrame {

    private final Room room;
    private final ArrayList<FurniturePlacement> placements;

    private int visiblePlacementCount = 0;

    private PlanPanel planPanel;
    private IsometricPanel isometricPanel;

    private JLabel animationStatus;
    private JLabel progressLabel;

    private JProgressBar progressBar;

    private Timer animationTimer;

    private JButton playButton;
    private JButton pauseButton;
    private JButton resetButton;

    private static final Color NAVY = new Color(29, 43, 63);
    private static final Color BLUE = new Color(48, 112, 190);
    private static final Color BACKGROUND = new Color(243, 246, 250);
    private static final Color TEXT = new Color(55, 68, 85);

    public RoomVisualizationScreen(
            JFrame parent,
            Room room,
            ArrayList<FurniturePlacement> placements) {

        this.room = room;

        this.placements = placements == null
                ? new ArrayList<>()
                : new ArrayList<>(placements);

        setTitle("RoomLens - Room Visualization");

        setSize(1150, 780);
        setMinimumSize(new Dimension(850, 620));
        setLocationRelativeTo(parent);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createInterface();
        createAnimationTimer();
    }

    // --------------------------------------------------
    // MAIN INTERFACE
    // --------------------------------------------------

    private void createInterface() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(20, 24, 18, 24));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);

        headingText.setLayout(
                new BoxLayout(headingText, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Room Visualization");

        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Explore your room design in 2D and 3D"
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(115, 125, 140));

        headingText.add(title);
        headingText.add(Box.createVerticalStrut(5));
        headingText.add(subtitle);

        JLabel brand = new JLabel("ROOMLENS");

        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(BLUE);

        header.add(headingText, BorderLayout.WEST);
        header.add(brand, BorderLayout.EAST);

        // VISUALIZATION PANELS

        planPanel = new PlanPanel();
        isometricPanel = new IsometricPanel();

        JTabbedPane tabs = new JTabbedPane();

        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(Color.WHITE);
        tabs.setForeground(TEXT);

        tabs.addTab("2D Floor Plan", planPanel);
        tabs.addTab("3D Room Preview", isometricPanel);

        // ANIMATION CONTROLS

        JPanel controls = new JPanel(
                new BorderLayout(10, 10)
        );

        controls.setBackground(Color.WHITE);

        controls.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 231, 239)
                        ),
                        new EmptyBorder(14, 16, 14, 16)
                )
        );

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        buttons.setOpaque(false);

        playButton = createButton(
                "Play",
                new Color(45, 145, 100)
        );

        pauseButton = createButton(
                "Pause",
                new Color(110, 120, 140)
        );

        resetButton = createButton(
                "Reset",
                new Color(190, 105, 75)
        );

        JButton export2D = createButton(
                "Export 2D PNG",
                BLUE
        );

        JButton export3D = createButton(
                "Export 3D PNG",
                new Color(105, 95, 170)
        );

        buttons.add(playButton);
        buttons.add(pauseButton);
        buttons.add(resetButton);
        buttons.add(export2D);
        buttons.add(export3D);

        JPanel progressArea = new JPanel(
                new BorderLayout(8, 6)
        );

        progressArea.setOpaque(false);

        animationStatus = new JLabel(
                "Ready to preview your room"
        );

        animationStatus.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        animationStatus.setForeground(TEXT);

        progressLabel = new JLabel(
                "0 / " + placements.size()
        );

        progressLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        progressLabel.setForeground(BLUE);

        JPanel progressHeading = new JPanel(new BorderLayout());

        progressHeading.setOpaque(false);

        progressHeading.add(
                animationStatus,
                BorderLayout.WEST
        );

        progressHeading.add(
                progressLabel,
                BorderLayout.EAST
        );

        progressBar = new JProgressBar(
                0,
                Math.max(1, placements.size())
        );

        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setForeground(BLUE);
        progressBar.setBackground(
                new Color(230, 235, 243)
        );

        progressBar.setPreferredSize(
                new Dimension(100, 8)
        );

        progressArea.add(
                progressHeading,
                BorderLayout.NORTH
        );

        progressArea.add(
                progressBar,
                BorderLayout.SOUTH
        );

        controls.add(buttons, BorderLayout.NORTH);
        controls.add(progressArea, BorderLayout.CENTER);

        // FOOTER

        JLabel note = new JLabel(
                "Note: The 3D furniture heights are illustrative estimates, "
                + "not measured product dimensions."
        );

        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(new Color(125, 132, 145));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(5, 2, 0, 2));

        footer.add(note, BorderLayout.CENTER);

        // EVENTS

        playButton.addActionListener(e -> playAnimation());

        pauseButton.addActionListener(e -> pauseAnimation());

        resetButton.addActionListener(e -> resetAnimation());

        export2D.addActionListener(e ->
                exportPanelAsPng(
                        planPanel,
                        "RoomLens-2D-Floor-Plan.png"
                )
        );

        export3D.addActionListener(e ->
                exportPanelAsPng(
                        isometricPanel,
                        "RoomLens-3D-Preview.png"
                )
        );

        // MAIN LAYOUT

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        center.add(tabs, BorderLayout.CENTER);
        center.add(controls, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        setContentPane(main);
    }

    // --------------------------------------------------
    // BUTTON STYLE
    // --------------------------------------------------

    private JButton createButton(String text, Color color) {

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
                new Dimension(125, 37)
        );

        return button;
    }

    // --------------------------------------------------
    // ANIMATION
    // --------------------------------------------------

    private void createAnimationTimer() {

        animationTimer = new Timer(650, event -> {

            if (visiblePlacementCount < placements.size()) {

                visiblePlacementCount++;

                refreshVisualizations();
                updateProgress();

            }

            if (visiblePlacementCount >= placements.size()) {

                animationTimer.stop();

                animationStatus.setText(
                        "Animation completed"
                );

                playButton.setEnabled(true);
            }
        });
    }

    private void playAnimation() {

        if (placements.isEmpty()) {

            animationStatus.setText(
                    "No furniture items available to animate"
            );

            return;
        }

        if (visiblePlacementCount >= placements.size()) {

            visiblePlacementCount = 0;

            refreshVisualizations();
            updateProgress();
        }

        animationTimer.start();

        animationStatus.setText(
                "Animation playing..."
        );
    }

    private void pauseAnimation() {

        animationTimer.stop();

        animationStatus.setText(
                "Animation paused"
        );
    }

    private void resetAnimation() {

        animationTimer.stop();

        visiblePlacementCount = 0;

        refreshVisualizations();
        updateProgress();

        animationStatus.setText(
                "Animation reset"
        );
    }

    private void updateProgress() {

        progressBar.setValue(visiblePlacementCount);

        progressLabel.setText(
                visiblePlacementCount
                + " / "
                + placements.size()
        );
    }

    private void refreshVisualizations() {

        if (planPanel != null) {
            planPanel.repaint();
        }

        if (isometricPanel != null) {
            isometricPanel.repaint();
        }
    }

    // --------------------------------------------------
    // PNG EXPORT
    // --------------------------------------------------

    private void exportPanelAsPng(
            JPanel panel,
            String suggestedFileName) {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
                "Export Room Visualization"
        );

        chooser.setSelectedFile(
                new File(suggestedFileName)
        );

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File outputFile = chooser.getSelectedFile();

        if (!outputFile.getName()
                .toLowerCase()
                .endsWith(".png")) {

            outputFile = new File(
                    outputFile.getAbsolutePath() + ".png"
            );
        }

        int previousVisibleCount = visiblePlacementCount;

        Dimension previousSize = panel.getSize();

        try {

            // Show all furniture in the exported image.

            visiblePlacementCount = placements.size();

            int imageWidth = Math.max(
                    panel.getWidth(),
                    panel.getPreferredSize().width
            );

            int imageHeight = Math.max(
                    panel.getHeight(),
                    panel.getPreferredSize().height
            );

            panel.setSize(imageWidth, imageHeight);
            panel.doLayout();

            BufferedImage image = new BufferedImage(
                    imageWidth,
                    imageHeight,
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D graphics = image.createGraphics();

            graphics.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            panel.paint(graphics);

            graphics.dispose();

            if (!ImageIO.write(image, "png", outputFile)) {

                throw new IOException(
                        "PNG image format is not available."
                );
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Image exported successfully:\n"
                    + outputFile.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException | RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not export image:\n"
                    + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            visiblePlacementCount = previousVisibleCount;

            panel.setSize(previousSize);

            refreshVisualizations();
            updateProgress();
        }
    }

    // --------------------------------------------------
    // BASE VISUALIZATION PANEL
    // --------------------------------------------------

    private abstract class VisualizationPanel extends JPanel {

        VisualizationPanel() {

            setBackground(
                    new Color(247, 249, 252)
            );

            setPreferredSize(
                    new Dimension(900, 560)
            );
        }

        protected Color furnitureColor(int index) {

            Color[] colors = {

                new Color(91, 145, 190),
                new Color(205, 145, 91),
                new Color(112, 165, 132),
                new Color(164, 132, 184),
                new Color(205, 177, 91),
                new Color(105, 165, 165)

            };

            return colors[index % colors.length];
        }

        protected void drawCenteredString(
                Graphics2D g,
                String text,
                int x,
                int y) {

            int width = g.getFontMetrics()
                    .stringWidth(text);

            g.drawString(
                    text,
                    x - width / 2,
                    y
            );
        }
    }

    // --------------------------------------------------
    // 2D FLOOR PLAN
    // --------------------------------------------------

    private class PlanPanel extends VisualizationPanel {

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            double roomLength = Math.max(
                    0.1,
                    room.getLength()
            );

            double roomWidth = Math.max(
                    0.1,
                    room.getWidth()
            );

            int margin = 85;

            double scale = Math.min(
                    (getWidth() - margin * 2.0) / roomLength,
                    (getHeight() - margin * 2.0) / roomWidth
            );

            scale = Math.max(1.0, scale);

            int roomPixelWidth = (int) Math.round(
                    roomLength * scale
            );

            int roomPixelHeight = (int) Math.round(
                    roomWidth * scale
            );

            int left = (
                    getWidth() - roomPixelWidth
            ) / 2;

            int top = (
                    getHeight() - roomPixelHeight
            ) / 2;

            // ROOM FLOOR

            g.setColor(Color.WHITE);

            g.fillRoundRect(
                    left,
                    top,
                    roomPixelWidth,
                    roomPixelHeight,
                    5,
                    5
            );

            // GRID

            g.setColor(new Color(232, 237, 244));

            int gridSpacing = Math.max(
                    15,
                    (int) (scale * 1.0)
            );

            for (int x = 0;
                    x <= roomPixelWidth;
                    x += gridSpacing) {

                g.drawLine(
                        left + x,
                        top,
                        left + x,
                        top + roomPixelHeight
                );
            }

            for (int y = 0;
                    y <= roomPixelHeight;
                    y += gridSpacing) {

                g.drawLine(
                        left,
                        top + y,
                        left + roomPixelWidth,
                        top + y
                );
            }

            // ROOM BORDER

            g.setColor(NAVY);

            g.setStroke(
                    new BasicStroke(4f)
            );

            g.drawRect(
                    left,
                    top,
                    roomPixelWidth,
                    roomPixelHeight
            );

            // ROOM DIMENSIONS

            g.setFont(
                    new Font("Segoe UI", Font.BOLD, 13)
            );

            g.setColor(TEXT);

            drawCenteredString(
                    g,
                    String.format(
                            "%.2f ft",
                            room.getLength()
                    ),
                    left + roomPixelWidth / 2,
                    top - 20
            );

            g.drawString(
                    String.format(
                            "%.2f ft",
                            room.getWidth()
                    ),
                    left + roomPixelWidth + 12,
                    top + roomPixelHeight / 2
            );

            // FURNITURE

            int count = Math.min(
                    placements.size(),
                    visiblePlacementCount
            );

            for (int i = 0; i < count; i++) {

                FurniturePlacement placement =
                        placements.get(i);

                if (placement == null
                        || placement.getFurniture() == null) {
                    continue;
                }

                Furniture item = placement.getFurniture();

                double furnitureWidth =
                        placement.isRotated()
                        ? item.getDepth()
                        : item.getWidth();

                double furnitureDepth =
                        placement.isRotated()
                        ? item.getWidth()
                        : item.getDepth();

                int x = left + (int) Math.round(
                        placement.getX() * scale
                );

                int y = top + (int) Math.round(
                        placement.getY() * scale
                );

                int pw = Math.max(
                        2,
                        (int) Math.round(
                                furnitureWidth * scale
                        )
                );

                int ph = Math.max(
                        2,
                        (int) Math.round(
                                furnitureDepth * scale
                        )
                );

                // FURNITURE SHADOW

                g.setColor(
                        new Color(30, 40, 50, 25)
                );

                g.fillRoundRect(
                        x + 4,
                        y + 4,
                        pw,
                        ph,
                        12,
                        12
                );

                // FURNITURE BODY

                g.setColor(
                        furnitureColor(i)
                );

                g.fillRoundRect(
                        x,
                        y,
                        pw,
                        ph,
                        12,
                        12
                );

                g.setColor(
                        new Color(45, 55, 65)
                );

                g.setStroke(
                        new BasicStroke(1.5f)
                );

                g.drawRoundRect(
                        x,
                        y,
                        pw,
                        ph,
                        12,
                        12
                );

                // LABEL

                g.setFont(
                        new Font("Segoe UI", Font.BOLD, 11)
                );

                g.setColor(
                        new Color(35, 45, 55)
                );

                String name = item.getName();

                if (pw > 60 && ph > 27) {

                    drawCenteredString(
                            g,
                            name,
                            x + pw / 2,
                            y + ph / 2 + 4
                    );

                } else {

                    g.drawString(
                            name,
                            x,
                            y - 6
                    );
                }
            }

            // EMPTY STATE

            if (visiblePlacementCount == 0) {

                g.setColor(
                        new Color(125, 135, 150)
                );

                g.setFont(
                        new Font("Segoe UI", Font.BOLD, 15)
                );

                String message = placements.isEmpty()
                        ? "No furniture placements to display"
                        : "Press Play to preview your furniture layout";

                drawCenteredString(
                        g,
                        message,
                        getWidth() / 2,
                        getHeight() / 2
                );
            }

            g.dispose();
        }
    }

    // --------------------------------------------------
    // 3D ISOMETRIC PREVIEW
    // --------------------------------------------------

    private class IsometricPanel extends VisualizationPanel {

        private double unit;
        private double originX;
        private double originY;

        private int sx(double x, double y) {

            return (int) Math.round(
                    originX + (x - y) * unit * 0.72
            );
        }

        private int sy(
                double x,
                double y,
                double z) {

            return (int) Math.round(
                    originY
                    + (x + y) * unit * 0.36
                    - z * unit * 0.72
            );
        }

        private Polygon polygon(double[][] points) {

            Polygon p = new Polygon();

            for (double[] point : points) {

                p.addPoint(
                        sx(point[0], point[1]),
                        sy(
                                point[0],
                                point[1],
                                point[2]
                        )
                );
            }

            return p;
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            double length = Math.max(
                    0.1,
                    room.getLength()
            );

            double width = Math.max(
                    0.1,
                    room.getWidth()
            );

            double height = Math.max(
                    0.1,
                    room.getHeight()
            );

            double largest = Math.max(
                    length + width,
                    height * 1.4
            );

            unit = Math.min(
                    (getWidth() - 180.0) / (largest * 1.44),
                    (getHeight() - 150.0) / (largest * 0.9)
            );

            unit = Math.max(2.0, unit);

            originX = getWidth() / 2.0;
            originY = getHeight() * 0.68;

            // FLOOR

            Polygon floor = polygon(new double[][]{

                {0, 0, 0},
                {length, 0, 0},
                {length, width, 0},
                {0, width, 0}

            });

            g.setColor(
                    new Color(225, 218, 203)
            );

            g.fillPolygon(floor);

            g.setColor(
                    new Color(110, 115, 120)
            );

            g.setStroke(
                    new BasicStroke(2f)
            );

            g.drawPolygon(floor);

            // BACK WALL

            Polygon backWall = polygon(new double[][]{

                {0, 0, 0},
                {length, 0, 0},
                {length, 0, height},
                {0, 0, height}

            });

            g.setColor(
                    new Color(220, 231, 239)
            );

            g.fillPolygon(backWall);

            g.setColor(
                    new Color(125, 145, 160)
            );

            g.drawPolygon(backWall);

            // SIDE WALL

            Polygon sideWall = polygon(new double[][]{

                {0, 0, 0},
                {0, width, 0},
                {0, width, height},
                {0, 0, height}

            });

            g.setColor(
                    new Color(198, 214, 226)
            );

            g.fillPolygon(sideWall);

            g.setColor(
                    new Color(125, 145, 160)
            );

            g.drawPolygon(sideWall);

            // FURNITURE

            int count = Math.min(
                    placements.size(),
                    visiblePlacementCount
            );

            for (int i = 0; i < count; i++) {

                FurniturePlacement placement =
                        placements.get(i);

                if (placement == null
                        || placement.getFurniture() == null) {
                    continue;
                }

                Furniture item = placement.getFurniture();

                double fw = placement.isRotated()
                        ? item.getDepth()
                        : item.getWidth();

                double fd = placement.isRotated()
                        ? item.getWidth()
                        : item.getDepth();

                double x = placement.getX();
                double y = placement.getY();

                double z = visualFurnitureHeight(item);

                // TOP FACE

                double[][] top = {

                    {x, y, z},
                    {x + fw, y, z},
                    {x + fw, y + fd, z},
                    {x, y + fd, z}

                };

                // FRONT FACE

                double[][] front = {

                    {x, y + fd, 0},
                    {x + fw, y + fd, 0},
                    {x + fw, y + fd, z},
                    {x, y + fd, z}

                };

                // RIGHT FACE

                double[][] right = {

                    {x + fw, y, 0},
                    {x + fw, y + fd, 0},
                    {x + fw, y + fd, z},
                    {x + fw, y, z}

                };

                Color base = furnitureColor(i);

                // FRONT

                g.setColor(
                        base.darker()
                );

                g.fillPolygon(
                        polygon(front)
                );

                g.setColor(
                        base.darker().darker()
                );

                g.drawPolygon(
                        polygon(front)
                );

                // RIGHT

                g.setColor(
                        base
                );

                g.fillPolygon(
                        polygon(right)
                );

                g.setColor(
                        base.darker()
                );

                g.drawPolygon(
                        polygon(right)
                );

                // TOP

                g.setColor(
                        base.brighter()
                );

                g.fillPolygon(
                        polygon(top)
                );

                g.setColor(
                        new Color(45, 50, 55)
                );

                g.drawPolygon(
                        polygon(top)
                );

                // LABEL

                int labelX = sx(
                        x + fw / 2,
                        y + fd / 2
                );

                int labelY = sy(
                        x + fw / 2,
                        y + fd / 2,
                        z
                ) - 6;

                g.setFont(
                        new Font("Segoe UI", Font.BOLD, 10)
                );

                g.setColor(
                        new Color(35, 40, 45)
                );

                drawCenteredString(
                        g,
                        item.getName(),
                        labelX,
                        labelY
                );
            }

            // EMPTY STATE

            if (visiblePlacementCount == 0) {

                g.setFont(
                        new Font("Segoe UI", Font.BOLD, 15)
                );

                g.setColor(
                        new Color(85, 95, 110)
                );

                drawCenteredString(
                        g,
                        placements.isEmpty()
                        ? "No furniture placements to display"
                        : "Press Play to preview your room",
                        getWidth() / 2,
                        55
                );
            }

            // ROOM DIMENSIONS

            g.setFont(
                    new Font("Segoe UI", Font.BOLD, 12)
            );

            g.setColor(TEXT);

            g.drawString(
                    String.format(
                            "Room: %.1f × %.1f × %.1f ft",
                            room.getLength(),
                            room.getWidth(),
                            room.getHeight()
                    ),
                    18,
                    25
            );

            g.dispose();
        }

        // Illustrative furniture heights.

        private double visualFurnitureHeight(Furniture item) {

            String category = (
                    item.getCategory() == null
                    ? ""
                    : item.getCategory()
            ).toLowerCase();

            String name = (
                    item.getName() == null
                    ? ""
                    : item.getName()
            ).toLowerCase();

            if (name.contains("wardrobe")
                    || name.contains("cabinet")
                    || name.contains("cupboard")) {

                return Math.min(
                        6.0,
                        room.getHeight() * 0.75
                );
            }

            if (name.contains("bed")
                    || name.contains("sofa")) {

                return 1.8;
            }

            if (name.contains("table")
                    || category.contains("table")) {

                return 2.5;
            }

            if (name.contains("chair")) {

                return 3.0;
            }

            return 2.0;
        }
    }
}
