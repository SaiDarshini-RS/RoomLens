package com.roomlensar.ui;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.Room;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FurnitureCatalogScreen extends JFrame {

    private final JFrame parent;
    private final Room room;

    private DefaultListModel<String> selectedModel;
    private JList<String> selectedList;

    private JLabel totalLabel;
    private JLabel areaLabel;
    private JLabel countLabel;

    private final ArrayList<Furniture> selectedFurniture =
            new ArrayList<>();

    private final ArrayList<Furniture> catalog =
            new ArrayList<>();

    private final Color BACKGROUND =
            new Color(243, 246, 250);

    private final Color PRIMARY =
            new Color(55, 115, 210);

    private final Color TEXT =
            new Color(35, 48, 65);

    public FurnitureCatalogScreen(JFrame parent, Room room) {

        this.parent = parent;
        this.room = room;

        setTitle("RoomLens - Furniture Catalog");
        setSize(1150, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                goBack();
            }
        });

        loadFurniture();
        createInterface();
    }

    private void loadFurniture() {

        catalog.add(new Furniture(
                "F001", "Single Bed", "Bedroom",
                3, 6.5, 8000
        ));

        catalog.add(new Furniture(
                "F002", "Double Bed", "Bedroom",
                5, 6.5, 18000
        ));

        catalog.add(new Furniture(
                "F003", "Sofa", "Living Room",
                6, 3, 15000
        ));

        catalog.add(new Furniture(
                "F004", "Wardrobe", "Bedroom",
                4, 2, 12000
        ));

        catalog.add(new Furniture(
                "F005", "Study Table", "Study",
                4, 2, 5000
        ));

        catalog.add(new Furniture(
                "F006", "Chair", "Study",
                2, 2, 2000
        ));

        catalog.add(new Furniture(
                "F007", "Dining Table", "Dining",
                4, 3, 10000
        ));

        catalog.add(new Furniture(
                "F008", "TV Unit", "Living Room",
                5, 1.5, 7000
        ));
    }

    private void createInterface() {

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        // HEADER

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Furniture Catalog");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Choose furniture and customize quantities for your room."
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(110, 120, 135));

        header.add(title);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        // FURNITURE CARDS

        JPanel cardsPanel = new JPanel(
                new GridLayout(0, 2, 18, 18)
        );

        cardsPanel.setBackground(BACKGROUND);
        cardsPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        for (Furniture furniture : catalog) {
            cardsPanel.add(createFurnitureCard(furniture));
        }

        JScrollPane catalogScroll = new JScrollPane(cardsPanel);
        catalogScroll.setBorder(null);
        catalogScroll.getViewport().setBackground(BACKGROUND);
        catalogScroll.getVerticalScrollBar().setUnitIncrement(18);

        JPanel catalogPanel = new JPanel(new BorderLayout(0, 12));
        catalogPanel.setOpaque(false);

        JLabel availableTitle = new JLabel("Available Furniture");
        availableTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        availableTitle.setForeground(TEXT);

        catalogPanel.add(availableTitle, BorderLayout.NORTH);
        catalogPanel.add(catalogScroll, BorderLayout.CENTER);

        // SELECTED FURNITURE PANEL

        JPanel selectedPanel = new JPanel(new BorderLayout(10, 12));
        selectedPanel.setBackground(Color.WHITE);
        selectedPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 238)
                        ),
                        new EmptyBorder(18, 18, 18, 18)
                )
        );

        JLabel selectedTitle = new JLabel("Your Selection");
        selectedTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        selectedTitle.setForeground(TEXT);

        selectedModel = new DefaultListModel<>();
        selectedList = new JList<>(selectedModel);

        selectedList.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        selectedList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        selectedList.setFixedCellHeight(48);

        JScrollPane selectedScroll = new JScrollPane(selectedList);
        selectedScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 233, 239)
                )
        );

        JButton removeButton = new JButton("Remove Selected");
        styleButton(removeButton, new Color(210, 75, 75));

        removeButton.addActionListener(e -> removeFurniture());

        selectedPanel.add(selectedTitle, BorderLayout.NORTH);
        selectedPanel.add(selectedScroll, BorderLayout.CENTER);
        selectedPanel.add(removeButton, BorderLayout.SOUTH);

        // RIGHT SIDE SUMMARY

        JPanel summary = new JPanel();
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBackground(new Color(248, 250, 253));
        summary.setBorder(new EmptyBorder(18, 15, 18, 15));

        JLabel summaryTitle = new JLabel("Project Summary");
        summaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        summaryTitle.setForeground(TEXT);

        countLabel = new JLabel("Furniture Items: 0");
        totalLabel = new JLabel("Estimated Cost: ₹0.00");
        areaLabel = new JLabel("Selected Area: 0.00 sq.ft");

        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        areaLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        totalLabel.setForeground(PRIMARY);
        countLabel.setForeground(TEXT);
        areaLabel.setForeground(TEXT);

        summary.add(summaryTitle);
        summary.add(Box.createVerticalStrut(18));
        summary.add(countLabel);
        summary.add(Box.createVerticalStrut(12));
        summary.add(totalLabel);
        summary.add(Box.createVerticalStrut(12));
        summary.add(areaLabel);

        JPanel rightPanel = new JPanel(new BorderLayout(0, 15));
        rightPanel.setOpaque(false);

        rightPanel.add(selectedPanel, BorderLayout.CENTER);
        rightPanel.add(summary, BorderLayout.SOUTH);

        // MAIN CONTENT

        JPanel body = new JPanel(new GridLayout(1, 2, 20, 0));
        body.setOpaque(false);

        body.add(catalogPanel);
        body.add(rightPanel);

        // NAVIGATION

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 5)
        );

        bottom.setOpaque(false);

        JButton backButton = new JButton("Back");
        JButton continueButton = new JButton("Continue to Layout");

        styleButton(backButton, new Color(115, 125, 140));
        styleButton(continueButton, PRIMARY);

        backButton.addActionListener(e -> goBack());
        continueButton.addActionListener(e -> continueToLayout());

        bottom.add(backButton);
        bottom.add(continueButton);

        main.add(header, BorderLayout.NORTH);
        main.add(body, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    private JPanel createFurnitureCard(Furniture furniture) {

        JPanel card = new JPanel(new BorderLayout(8, 10));

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 226, 235)
                        ),
                        new EmptyBorder(16, 16, 16, 16)
                )
        );

        JLabel name = new JLabel(furniture.getName());
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(TEXT);

        JLabel category = new JLabel(furniture.getCategory());
        category.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        category.setForeground(new Color(115, 125, 140));

        JLabel dimensions = new JLabel(
                String.format(
                        "Dimensions: %.1f ft × %.1f ft",
                        furniture.getWidth(),
                        furniture.getDepth()
                )
        );

        dimensions.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel price = new JLabel(
                String.format("₹%.2f", furniture.getPrice())
        );

        price.setFont(new Font("Segoe UI", Font.BOLD, 17));
        price.setForeground(PRIMARY);

        JPanel information = new JPanel();
        information.setLayout(new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setOpaque(false);

        information.add(name);
        information.add(Box.createVerticalStrut(4));
        information.add(category);
        information.add(Box.createVerticalStrut(12));
        information.add(dimensions);
        information.add(Box.createVerticalStrut(8));
        information.add(price);

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        controls.setOpaque(false);

        JSpinner quantity = new JSpinner(
                new SpinnerNumberModel(1, 1, 20, 1)
        );

        quantity.setPreferredSize(new Dimension(65, 32));

        JButton addButton = new JButton("Add");
        styleButton(addButton, PRIMARY);

        addButton.addActionListener(e -> {

            int amount = (Integer) quantity.getValue();

            addFurniture(furniture, amount);

        });

        controls.add(new JLabel("Qty:"));
        controls.add(quantity);
        controls.add(addButton);

        card.add(information, BorderLayout.CENTER);
        card.add(controls, BorderLayout.SOUTH);

        return card;
    }

    private void styleButton(JButton button, Color color) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(new Dimension(155, 38));
    }

    private void addFurniture(Furniture selected, int quantity) {

        Furniture item = new Furniture(
                selected.getId(),
                selected.getName(),
                selected.getCategory(),
                selected.getWidth(),
                selected.getDepth(),
                selected.getPrice()
        );

        item.setQuantity(quantity);

        selectedFurniture.add(item);

        selectedModel.addElement(
                item.getName()
                + " | Qty: " + item.getQuantity()
                + " | ₹" + String.format(
                        "%.2f", item.getTotalPrice()
                )
                + " | Area: " + String.format(
                        "%.2f",
                        item.getArea() * item.getQuantity()
                ) + " sq.ft"
        );

        updateSummary();
    }

    private void removeFurniture() {

        int index = selectedList.getSelectedIndex();

        if (index >= 0) {

            selectedFurniture.remove(index);
            selectedModel.remove(index);

            updateSummary();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item to remove."
            );
        }
    }

    private void updateSummary() {

        double totalCost = 0;
        double totalArea = 0;
        int totalCount = 0;

        for (Furniture item : selectedFurniture) {

            totalCost += item.getTotalPrice();

            totalArea += item.getArea() * item.getQuantity();

            totalCount += item.getQuantity();
        }

        countLabel.setText(
                "Furniture Items: " + totalCount
        );

        totalLabel.setText(
                String.format(
                        "Estimated Cost: ₹%.2f",
                        totalCost
                )
        );

        areaLabel.setText(
                String.format(
                        "Selected Area: %.2f sq.ft",
                        totalArea
                )
        );
    }

    private void continueToLayout() {

        if (selectedFurniture.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please add at least one furniture item.",
                    "No Furniture Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        AutoLayoutScreen autoScreen =
                new AutoLayoutScreen(
                        this,
                        room,
                        selectedFurniture
                );

        autoScreen.setVisible(true);
        setVisible(false);
    }

    private void goBack() {

        dispose();

        if (parent != null) {
            parent.setVisible(true);
        }
    }

    public ArrayList<Furniture> getSelectedFurniture() {

        return new ArrayList<>(selectedFurniture);
    }
}
