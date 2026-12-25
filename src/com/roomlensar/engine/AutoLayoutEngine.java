
package com.roomlensar.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.roomlensar.models.Room;
import com.roomlensar.models.Furniture;

public class AutoLayoutEngine {

    public static class Placement {

        private final Furniture furniture;
        private final double x;
        private final double y;
        private final boolean rotated;

        public Placement(
                Furniture furniture,
                double x,
                double y,
                boolean rotated) {

            this.furniture = furniture;
            this.x = x;
            this.y = y;
            this.rotated = rotated;
        }

        public Furniture getFurniture() {
            return furniture;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public boolean isRotated() {
            return rotated;
        }

        public double getWidth() {
            return rotated
                    ? furniture.getDepth()
                    : furniture.getWidth();
        }

        public double getDepth() {
            return rotated
                    ? furniture.getWidth()
                    : furniture.getDepth();
        }
    }

    public static class LayoutOption {

        private final String name;
        private final List<Placement> placements;
        private final double score;
        private final double usedArea;

        public LayoutOption(
                String name,
                List<Placement> placements,
                double score,
                double usedArea) {

            this.name = name;
            this.placements = placements;
            this.score = score;
            this.usedArea = usedArea;
        }

        public String getName() {
            return name;
        }

        public List<Placement> getPlacements() {
            return Collections.unmodifiableList(placements);
        }

        public double getScore() {
            return score;
        }

        public double getUsedArea() {
            return usedArea;
        }
    }

    private final Room room;

    public AutoLayoutEngine(Room room) {
        this.room = room;
    }

    public List<LayoutOption> generateLayouts(
            List<Furniture> furnitureList) {

        List<LayoutOption> results = new ArrayList<>();

        if (furnitureList == null || furnitureList.isEmpty()) {
            return results;
        }

        List<Furniture> expanded = expandFurniture(furnitureList);

        if (expanded.isEmpty()) {
            return results;
        }

        String[] strategies = {
            "Standard Arrangement",
            "Rotated Arrangement",
            "Compact Arrangement"
        };

        for (int strategy = 0;
                strategy < strategies.length;
                strategy++) {

            LayoutOption option =
                    generateOne(expanded, strategies[strategy], strategy);

            if (option != null) {
                results.add(option);
            }
        }

        results.sort(
            Comparator.comparingDouble(
                LayoutOption::getScore
            ).reversed()
        );

        return results;
    }

    private List<Furniture> expandFurniture(
            List<Furniture> furnitureList) {

        List<Furniture> expanded = new ArrayList<>();

        for (Furniture furniture : furnitureList) {

            if (furniture == null ||
                    furniture.getQuantity() < 1) {
                continue;
            }

            for (int i = 0;
                    i < furniture.getQuantity();
                    i++) {

                Furniture copy = new Furniture(
                    furniture.getId(),
                    furniture.getName(),
                    furniture.getCategory(),
                    furniture.getWidth(),
                    furniture.getDepth(),
                    furniture.getPrice()
                );

                expanded.add(copy);
            }
        }

        furnitureList.sort(
            Comparator.comparingDouble(
                (Furniture f) -> f.getWidth() * f.getDepth()
            ).reversed()
        );

        return expanded;
    }

    private LayoutOption generateOne(
            List<Furniture> furniture,
            String name,
            int strategy) {

        List<Placement> placements = new ArrayList<>();

        double margin = strategy == 2 ? 0.1 : 0.25;
        double gap = strategy == 2 ? 0.15 : 0.35;

        double cursorX = margin;
        double cursorY = margin;
        double rowDepth = 0;

        for (Furniture item : furniture) {

            boolean rotated = strategy == 1;

            double w = rotated
                    ? item.getDepth()
                    : item.getWidth();

            double d = rotated
                    ? item.getWidth()
                    : item.getDepth();

            if (w + 2 * margin > room.getLength() ||
                    d + 2 * margin > room.getWidth()) {

                return null;
            }

            if (cursorX + w > room.getLength() - margin) {

                cursorX = margin;
                cursorY += rowDepth + gap;
                rowDepth = 0;
            }

            if (cursorY + d > room.getWidth() - margin) {
                return null;
            }

            Placement placement = new Placement(
                item,
                cursorX,
                cursorY,
                rotated
            );

            for (Placement existing : placements) {

                if (overlaps(placement, existing)) {
                    return null;
                }
            }

            placements.add(placement);

            cursorX += w + gap;

            rowDepth = Math.max(rowDepth, d);
        }

        double usedArea = 0;

        for (Placement placement : placements) {
            usedArea += placement.getWidth()
                    * placement.getDepth();
        }

        double roomArea = room.calculateArea();

        double utilization = usedArea / roomArea;

        // Lower utilization is not always better; this is
        // a simple first-version ranking heuristic.
        double score = 100 - Math.abs(
                utilization - 0.45
        ) * 100;

        return new LayoutOption(
            name,
            placements,
            Math.max(0, score),
            usedArea
        );
    }

    private boolean overlaps(
            Placement a,
            Placement b) {

        return a.getX() < b.getX() + b.getWidth()
                && a.getX() + a.getWidth() > b.getX()
                && a.getY() < b.getY() + b.getDepth()
                && a.getY() + a.getDepth() > b.getY();
    }
}
