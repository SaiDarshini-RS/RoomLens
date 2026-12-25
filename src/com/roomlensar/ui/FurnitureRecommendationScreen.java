
package com.roomlensar.ui;

import com.roomlensar.engine.FurniturePredictionEngine;
import com.roomlensar.engine.FurniturePredictionEngine.Prediction;
import com.roomlensar.engine.FurnitureRecommendationEngine;
import com.roomlensar.models.Furniture;
import com.roomlensar.models.FurniturePlacement;
import com.roomlensar.models.Room;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class FurnitureRecommendationScreen extends JFrame {

    public FurnitureRecommendationScreen(
            JFrame parent,
            Room room,
            ArrayList<FurniturePlacement> placements,
            double budget) {

        setTitle("RoomLens - Smart Recommendations");
        setSize(760, 650);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea recommendationsArea = new JTextArea();
        recommendationsArea.setEditable(false);
        recommendationsArea.setLineWrap(true);
        recommendationsArea.setWrapStyleWord(true);
        recommendationsArea.setFont(new Font("Arial", Font.PLAIN, 15));
        recommendationsArea.setBorder(
                BorderFactory.createEmptyBorder(16, 16, 16, 16));

        StringBuilder content = new StringBuilder();

        content.append("ROOMLENS SMART FURNITURE RECOMMENDATIONS\n");
        content.append("========================================\n\n");

        // Part 1: Existing rule-based recommendations
        content.append("1. RULE-BASED RECOMMENDATIONS\n");
        content.append("----------------------------------------\n\n");

        FurnitureRecommendationEngine recommendationEngine =
                new FurnitureRecommendationEngine();

        for (String recommendation :
                recommendationEngine.generateRecommendations(
                        room, placements, budget)) {

            content.append("• ")
                    .append(recommendation)
                    .append("\n\n");
        }

        // Part 2: Machine learning predictions
        content.append("\n2. MACHINE LEARNING PREDICTIONS\n");
        content.append("----------------------------------------\n\n");

        FurniturePredictionEngine predictionEngine = null;

        try {
            predictionEngine = new FurniturePredictionEngine();

            content.append("Random Forest model loaded successfully.\n\n");

        } catch (Exception e) {

            content.append("ML model could not be loaded.\n");
            content.append("Reason: ")
                    .append(e.getMessage())
                    .append("\n\n");

            content.append(
                    "Please check that the trained model files exist "
                    + "inside the models folder.\n\n");
        }

        if (predictionEngine != null) {

            if (placements == null || placements.isEmpty()) {

                content.append(
                        "No furniture placements are available for prediction.\n");

            } else {

                double totalOccupiedArea = 0;
                double totalFurnitureCost = 0;

                for (FurniturePlacement placement : placements) {

                    if (placement == null
                            || placement.getFurniture() == null) {
                        continue;
                    }

                    Furniture furniture = placement.getFurniture();

                    totalOccupiedArea +=
                            furniture.getWidth() * furniture.getDepth();

                    totalFurnitureCost += furniture.getPrice();
                }

                double roomArea = room.calculateArea();

                content.append(String.format(
                        "Room area: %.2f sq.ft\n", roomArea));

                content.append(String.format(
                        "Occupied furniture area: %.2f sq.ft\n",
                        totalOccupiedArea));

                content.append(String.format(
                        "Furniture budget: Rs. %.2f\n\n", budget));

                for (int i = 0; i < placements.size(); i++) {

                    FurniturePlacement placement = placements.get(i);

                    if (placement == null
                            || placement.getFurniture() == null) {
                        continue;
                    }

                    Furniture furniture = placement.getFurniture();

                    // Calculate the room state before adding this item.
                    double occupiedAreaBefore =
                            totalOccupiedArea
                            - furniture.getWidth() * furniture.getDepth();

                    double remainingBudgetBefore =
                            budget - (totalFurnitureCost
                            - furniture.getPrice());

                    // Check whether another item of the same category exists.
                    boolean categoryAlreadyPresent = false;

                    String currentCategory =
                            furniture.getCategory() == null
                            ? ""
                            : furniture.getCategory();

                    for (int j = 0; j < placements.size(); j++) {

                        if (i == j) {
                            continue;
                        }

                        FurniturePlacement otherPlacement = placements.get(j);

                        if (otherPlacement == null
                                || otherPlacement.getFurniture() == null) {
                            continue;
                        }

                        String otherCategory =
                                otherPlacement.getFurniture().getCategory();

                        if (otherCategory != null
                                && otherCategory.equalsIgnoreCase(
                                        currentCategory)) {

                            categoryAlreadyPresent = true;
                            break;
                        }
                    }

                    content.append("Furniture: ")
                            .append(furniture.getName())
                            .append("\n");

                    try {

                        Prediction prediction =
                                predictionEngine.predict(
                                        room.getLength(),
                                        room.getWidth(),
                                        room.getHeight(),
                                        Math.max(0, occupiedAreaBefore),
                                        remainingBudgetBefore,
                                        furniture,
                                        placement.isRotated(),
                                        categoryAlreadyPresent);

                        content.append("Prediction: ")
                                .append(prediction.getMessage())
                                .append("\n");

                        if (prediction.isRuleBasedDecision()) {

                                content.append("Validation reason: ")
                                        .append(prediction.getReason())
                                        .append("\n");

                                } else {

                                content.append(String.format(
                                        "Model confidence: %.2f%%\n",
                                        prediction.getConfidence()));
                                }

                    } catch (Exception e) {

                        content.append("Prediction unavailable: ")
                                .append(e.getMessage())
                                .append("\n");
                    }

                    content.append("\n");
                }
            }
        }

        content.append("\n----------------------------------------\n");
        content.append("IMPORTANT NOTE\n");
        content.append(
                "ML predictions are based on a synthetic training dataset. "
                + "They are experimental estimates, not guaranteed "
                + "interior-design decisions.\n");

        content.append(
                "Always verify furniture dimensions, door access, "
                + "windows, and walking clearance before finalizing "
                + "your room layout.\n");

        recommendationsArea.setText(content.toString());
        recommendationsArea.setCaretPosition(0);

        add(new JScrollPane(recommendationsArea), BorderLayout.CENTER);
    }
}
