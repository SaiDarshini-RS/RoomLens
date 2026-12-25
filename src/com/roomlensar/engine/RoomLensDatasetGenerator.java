
package com.roomlensar.engine;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class RoomLensDatasetGenerator {

    private static final int TOTAL_ROWS = 800;
    private static final Random RANDOM = new Random(42);

    private static final String[] CATEGORIES = {
        "Bed", "Sofa", "Wardrobe", "Chair",
        "Table", "Desk", "Cabinet", "Shelf"
    };

    public static void main(String[] args) {

        File folder = new File("data");

        if (!folder.exists() && !folder.mkdirs()) {
            System.out.println("Could not create data folder.");
            return;
        }

        File file = new File(folder, "roomlens_training_dataset.csv");

        String[] header = {
            "room_length_ft",
            "room_width_ft",
            "room_height_ft",
            "occupied_floor_area_sqft",
            "budget_remaining_inr",
            "candidate_category",
            "candidate_width_ft",
            "candidate_depth_ft",
            "candidate_price_inr",
            "candidate_rotated",
            "category_already_present",
            "target_suitable"
        };

        try (FileWriter writer = new FileWriter(file)) {

            writer.write(String.join(",", header) + "\n");

            for (int i = 0; i < TOTAL_ROWS; i++) {

                double length = random(8, 25);
                double width = random(8, 20);
                double height = random(8, 12);

                double roomArea = length * width;
                double occupied = roomArea * random(0.05, 0.65);
                double budget = random(2000, 80000);

                int categoryIndex =
                    RANDOM.nextInt(CATEGORIES.length);

                String category = CATEGORIES[categoryIndex];

                double furnitureWidth = random(1.5, 7);
                double furnitureDepth = random(1.5, 7);

                double price = random(1500, 25000);

                int rotated = RANDOM.nextBoolean() ? 1 : 0;
                int alreadyPresent = RANDOM.nextBoolean() ? 1 : 0;

                double actualWidth =
                    rotated == 1 ? furnitureDepth : furnitureWidth;

                double actualDepth =
                    rotated == 1 ? furnitureWidth : furnitureDepth;

                boolean fits =
                    actualWidth <= length &&
                    actualDepth <= width;

                boolean withinBudget = price <= budget;

                double newUtilization =
                    (occupied + furnitureWidth * furnitureDepth)
                    / roomArea;

                boolean spaceAvailable = newUtilization <= 0.70;

                boolean suitable =
                    fits &&
                    withinBudget &&
                    spaceAvailable;

                int target = suitable ? 1 : 0;

                writer.write(String.format(
                    java.util.Locale.US,
                    "%.2f,%.2f,%.2f,%.2f,%.2f,%s,%.2f,%.2f,%.2f,%d,%d,%d%n",
                    length,
                    width,
                    height,
                    occupied,
                    budget,
                    category,
                    furnitureWidth,
                    furnitureDepth,
                    price,
                    rotated,
                    alreadyPresent,
                    target
                ));
            }

            System.out.println("Dataset created successfully!");
            System.out.println("Total examples: " + TOTAL_ROWS);
            System.out.println("Saved at: " + file.getAbsolutePath());

        } catch (IOException e) {
            System.out.println("Dataset generation failed: " + e.getMessage());
        }
    }

    private static double random(double min, double max) {
        return min + RANDOM.nextDouble() * (max - min);
    }
}
