
package com.roomlensar.ui;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.Room;
import com.roomlensar.engine.AutoLayoutEngine;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LayoutComparisonScreen extends JFrame {

    private final Room room;
    private final ArrayList<Furniture> furniture;
    private final List<AutoLayoutEngine.LayoutOption> layouts;

    private JTable comparisonTable;
    private JTextArea recommendationArea;

    public LayoutComparisonScreen(
            JFrame parent,
            Room room,
            ArrayList<Furniture> furniture,
            List<AutoLayoutEngine.LayoutOption> layouts) {

        this.room = room;
        this.furniture = furniture;
        this.layouts = layouts;

        setTitle("RoomLens - Layout Comparison");
        setSize(900, 650);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildUI();
    }

    private void buildUI() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("Compare Furniture Layouts");
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        mainPanel.add(heading, BorderLayout.NORTH);

        String[] columns = {
                "Layout",
                "Placed Items",
                "Furniture Cost",
                "Used Area (sq ft)",
                "Free Area (sq ft)",
                "Score"
        };

        DefaultTableModel model =
                new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        for (AutoLayoutEngine.LayoutOption option : layouts) {

            double cost = 0;

            for (Furniture item : furniture) {
                cost += item.getTotalPrice();
            }

            double roomArea = room.calculateArea();
            double usedArea = option.getUsedArea();
            double freeArea = Math.max(0, roomArea - usedArea);

            model.addRow(new Object[]{
                    option.getName(),
                    option.getPlacements().size(),
                    String.format("₹%.2f", cost),
                    String.format("%.2f", usedArea),
                    String.format("%.2f", freeArea),
                    String.format("%.2f", option.getScore())
            });
        }

        comparisonTable = new JTable(model);
        comparisonTable.setRowHeight(30);
        comparisonTable.setFont(new Font("Arial", Font.PLAIN, 13));

        JScrollPane tableScroll = new JScrollPane(comparisonTable);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(tableScroll, BorderLayout.CENTER);

        recommendationArea = new JTextArea(5, 30);
        recommendationArea.setEditable(false);
        recommendationArea.setLineWrap(true);
        recommendationArea.setWrapStyleWord(true);
        recommendationArea.setFont(new Font("Arial", Font.PLAIN, 14));

        centerPanel.add(
                new JScrollPane(recommendationArea),
                BorderLayout.SOUTH
        );

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        bottomPanel.setOpaque(false);

        JButton recommendButton =
                new JButton("Recommend Best Layout");

        JButton saveButton =
                new JButton("Save Preferred Layout");

        JButton closeButton =
                new JButton("Close");

        bottomPanel.add(recommendButton);
        bottomPanel.add(saveButton);
        bottomPanel.add(closeButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        recommendButton.addActionListener(e -> recommendLayout());
        saveButton.addActionListener(e -> savePreferredLayout());
        closeButton.addActionListener(e -> dispose());

        add(mainPanel);

        if (layouts.isEmpty()) {
            recommendButton.setEnabled(false);
            saveButton.setEnabled(false);
            recommendationArea.setText(
                    "No valid layouts are available to compare."
            );
        } else {
            recommendLayout();
        }
    }

    private void recommendLayout() {

        if (layouts.isEmpty()) {
            return;
        }

        AutoLayoutEngine.LayoutOption best =
                layouts.get(0);

        for (AutoLayoutEngine.LayoutOption option : layouts) {
            if (option.getScore() > best.getScore()) {
                best = option;
            }
        }

        int index = layouts.indexOf(best);

        comparisonTable.setRowSelectionInterval(index, index);

        double roomArea = room.calculateArea();
        double freeArea = Math.max(
                0,
                roomArea - best.getUsedArea()
        );

        recommendationArea.setText(
                "RECOMMENDED LAYOUT: " + best.getName()
                + "\nScore: " + String.format("%.2f", best.getScore())
                + "\nFurniture successfully placed: "
                + best.getPlacements().size()
                + "\nUsed floor area: "
                + String.format("%.2f", best.getUsedArea())
                + " sq ft"
                + "\nRemaining floor area: "
                + String.format("%.2f", freeArea)
                + " sq ft"
        );
    }

    private void savePreferredLayout() {

        int selectedRow =
                comparisonTable.getSelectedRow();

        if (selectedRow < 0 || selectedRow >= layouts.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a layout first."
            );
            return;
        }

        AutoLayoutEngine.LayoutOption selected =
                layouts.get(selectedRow);

        String message =
                "Selected layout: " + selected.getName()
                + "\nScore: " + selected.getScore()
                + "\n\nSave this layout as your preferred option?";

        int choice = JOptionPane.showConfirmDialog(
                this,
                message,
                "Save Preferred Layout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preferred layout selected successfully!\n"
                    + "Project-file persistence will be added in a later step."
            );
        }
    }
}
