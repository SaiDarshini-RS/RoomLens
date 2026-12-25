package com.roomlensar.ui;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.FurniturePlacement;
import com.roomlensar.models.Room;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Displays a cost breakdown and budget check for the furniture in a room layout. */
public class CostEstimationScreen extends JFrame {

    private final JFrame parent;
    private final Room room;
    private final ArrayList<FurniturePlacement> placements;
    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    private final JTextField budgetField = new JTextField("50000", 12);
    private final JLabel totalLabel = new JLabel();
    private final JLabel budgetStatusLabel =
            new JLabel("Enter a budget and click Check Budget.");
    private final double furnitureTotal;

    public CostEstimationScreen(JFrame parent, Room room,
            ArrayList<FurniturePlacement> placements) {
        this.parent = parent;
        this.room = room;
        this.placements = placements == null
                ? new ArrayList<>() : new ArrayList<>(placements);
        this.furnitureTotal = calculateFurnitureTotal();

        setTitle("RoomLens - Cost Estimation");
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        buildInterface();
        updateBudgetStatus();
    }

    private void buildInterface() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel heading = new JLabel("Furniture Cost Estimation", SwingConstants.LEFT);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        JLabel roomInfo = new JLabel(String.format(
                "Room: %.1f × %.1f ft     Floor area: %.2f sq.ft     Furniture pieces: %d",
                room.getLength(), room.getWidth(), room.calculateArea(), placements.size()));

        JPanel header = new JPanel(new BorderLayout(5, 8));
        header.add(heading, BorderLayout.NORTH);
        header.add(roomInfo, BorderLayout.SOUTH);

        String[] columns = {"Furniture", "Width (ft)", "Depth (ft)", "Unit price", "Total"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (FurniturePlacement placement : placements) {
            if (placement == null || placement.getFurniture() == null) continue;
            Furniture item = placement.getFurniture();
            double width = placement.isRotated() ? item.getDepth() : item.getWidth();
            double depth = placement.isRotated() ? item.getWidth() : item.getDepth();
            model.addRow(new Object[]{item.getName(),
                    String.format("%.2f", width),
                    String.format("%.2f", depth),
                    currency.format(item.getPrice()),
                    currency.format(item.getPrice())});
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);

        JPanel costPanel = new JPanel(new BorderLayout(5, 8));
        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));
        totalLabel.setText("Furniture total: " + currency.format(furnitureTotal));
        costPanel.add(totalLabel, BorderLayout.NORTH);

        JPanel budgetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        budgetPanel.add(new JLabel("Your budget (₹):"));
        budgetPanel.add(budgetField);

        JButton checkBudgetButton = new JButton("Check Budget");
        checkBudgetButton.addActionListener(e -> updateBudgetStatus());
        budgetPanel.add(checkBudgetButton);

        JButton recommendationButton = new JButton("Smart Recommendations");
        recommendationButton.addActionListener(e -> openRecommendations());
        budgetPanel.add(recommendationButton);

        costPanel.add(budgetPanel, BorderLayout.CENTER);
        budgetStatusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        costPanel.add(budgetStatusLabel, BorderLayout.SOUTH);

        JButton visualizeButton = new JButton("View Room 2D / 3D");
        visualizeButton.addActionListener(e -> {
            RoomVisualizationScreen visualization =
                    new RoomVisualizationScreen(this, room, placements);
            visualization.setVisible(true);
        });

        JButton backButton = new JButton("Back to Layout");
        backButton.addActionListener(e -> {
            dispose();
            if (parent != null) parent.setVisible(true);
        });

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(visualizeButton);
        buttons.add(backButton);
        buttons.add(closeButton);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(costPanel, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);
        setContentPane(main);
    }

    private double calculateFurnitureTotal() {
        double total = 0;
        for (FurniturePlacement placement : placements) {
            if (placement != null && placement.getFurniture() != null) {
                total += placement.getFurniture().getPrice();
            }
        }
        return total;
    }

    private double readBudget() {
        String value = budgetField.getText().trim().replace(",", "");
        double budget = Double.parseDouble(value);
        if (!Double.isFinite(budget) || budget < 0) {
            throw new NumberFormatException("Budget must be a non-negative number.");
        }
        return budget;
    }

    private void updateBudgetStatus() {
        try {
            double budget = readBudget();
            double difference = budget - furnitureTotal;
            if (difference >= 0) {
                budgetStatusLabel.setText(
                        "Within budget — remaining: " + currency.format(difference));
            } else {
                budgetStatusLabel.setText(
                        "Over budget by: " + currency.format(-difference));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid non-negative budget amount.",
                    "Invalid Budget", JOptionPane.WARNING_MESSAGE);
            budgetStatusLabel.setText("Please correct the budget amount.");
        }
    }

    private void openRecommendations() {
        double budget;
        try {
            budget = readBudget();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid non-negative budget before requesting recommendations.",
                    "Invalid Budget", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FurnitureRecommendationScreen screen =
                new FurnitureRecommendationScreen(this, room, placements, budget);
        screen.setVisible(true);
    }
}
