package com.roomlensar.engine;

import com.roomlensar.models.Furniture;
import com.roomlensar.models.FurniturePlacement;
import com.roomlensar.models.Room;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Rule-based room and furniture recommendations.
 * This is a transparent heuristic engine, not a trained ML model.
 */
public class FurnitureRecommendationEngine {

    public List<String> generateRecommendations(
            Room room,
            List<FurniturePlacement> placements,
            double budget) {

        List<String> tips = new ArrayList<>();

        if (room == null) {
            tips.add("Room information is unavailable, so room-fit recommendations cannot be calculated.");
            return tips;
        }

        List<FurniturePlacement> valid = new ArrayList<>();
        if (placements != null) {
            for (FurniturePlacement p : placements) {
                if (p != null && p.getFurniture() != null) {
                    valid.add(p);
                }
            }
        }

        double roomArea = room.calculateArea();
        double usedArea = 0.0;
        double totalCost = 0.0;
        boolean hasSeating = false;
        boolean hasStorage = false;
        boolean hasWorkSurface = false;

        for (FurniturePlacement p : valid) {
            Furniture f = p.getFurniture();
            double w = p.isRotated() ? f.getDepth() : f.getWidth();
            double d = p.isRotated() ? f.getWidth() : f.getDepth();

            usedArea += Math.max(0, w) * Math.max(0, d);
            totalCost += Math.max(0, f.getPrice());

            String category = safe(f.getCategory()).toLowerCase(Locale.ROOT);
            String name = safe(f.getName()).toLowerCase(Locale.ROOT);
            String combined = category + " " + name;

            if (containsAny(combined, "sofa", "chair", "seat", "seating", "stool")) {
                hasSeating = true;
            }
            if (containsAny(combined, "wardrobe", "storage", "cabinet", "shelf", "cupboard")) {
                hasStorage = true;
            }
            if (containsAny(combined, "table", "desk", "workstation", "study")) {
                hasWorkSurface = true;
            }

            if (w > room.getLength() || d > room.getWidth()) {
                tips.add("Check the fit of " + f.getName()
                        + ": its placed dimensions may exceed one of the room dimensions.");
            }
        }

        if (valid.isEmpty()) {
            tips.add("No furniture placements were supplied. Add furniture in the layout editor to receive fit and space recommendations.");
        } else {
            double utilization = roomArea > 0 ? (usedArea / roomArea) * 100.0 : 0.0;

            tips.add(String.format(Locale.ROOT,
                    "Floor-area estimate: furniture footprints use %.1f%% of the %.2f sq.ft room area.",
                    utilization, roomArea));

            if (utilization > 70.0) {
                tips.add("The furniture footprint is high. Consider removing or downsizing one or more pieces to preserve walking space.");
            } else if (utilization > 0.0 && utilization < 25.0) {
                tips.add("The furniture footprint is relatively low. If the room needs more function, you may have space for another suitable piece.");
            } else {
                tips.add("The furniture footprint is within a moderate range. Check door access and clear walking paths in the floor plan.");
            }

            if (!hasSeating) {
                tips.add("Optional idea: consider whether the room needs seating, such as a chair or sofa.");
            }
            if (!hasStorage) {
                tips.add("Optional idea: consider whether storage, such as a wardrobe, cabinet, or shelf, would be useful.");
            }
            if (!hasWorkSurface) {
                tips.add("Optional idea: consider a table or desk if the room needs a work or study surface.");
            }
        }

        if (budget >= 0) {
            double remaining = budget - totalCost;
            if (remaining < 0) {
                tips.add(String.format(Locale.ROOT,
                        "Budget check: the current furniture total is ₹%.2f over the entered budget. Review optional or high-cost pieces.",
                        -remaining));
            } else {
                tips.add(String.format(Locale.ROOT,
                        "Budget check: approximately ₹%.2f remains from the entered budget.",
                        remaining));
            }
        } else {
            tips.add("Enter a valid non-negative budget to receive budget-aware recommendations.");
        }

        tips.add("These suggestions are rule-based estimates. Confirm real clearances, doors, windows, and walking paths before finalizing the room.");
        return tips;
    }

    private static boolean containsAny(String text, String... words) {
        for (String word : words) {
            if (text.contains(word)) return true;
        }
        return false;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}

