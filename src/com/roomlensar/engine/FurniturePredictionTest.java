
package com.roomlensar.engine;

import com.roomlensar.models.Furniture;
import com.roomlensar.engine.FurniturePredictionEngine.Prediction;

public class FurniturePredictionTest {

    public static void main(String[] args) {

        try {

            FurniturePredictionEngine engine =
                    new FurniturePredictionEngine();

            System.out.println("==================================");
            System.out.println("ROOMLENS ML PREDICTION TEST");
            System.out.println("==================================\n");

            // Test 1: Furniture too large for the room
            Furniture oversizedBed = new Furniture(
                    "TEST01", "Oversized Bed", "Bed",
                    15, 12, 8000);

            testPrediction(
                    engine,
                    "TEST 1 - Oversized Furniture",
                    oversizedBed,
                    10, 10, 9,
                    40, 20000);

            // Test 2: Furniture exceeds remaining budget
            Furniture expensiveSofa = new Furniture(
                    "TEST02", "Expensive Sofa", "Sofa",
                    6, 3, 50000);

            testPrediction(
                    engine,
                    "TEST 2 - Budget Exceeded",
                    expensiveSofa,
                    15, 12, 10,
                    40, 10000);

            // Test 3: Occupied floor area exceeds 70%
            Furniture largeTable = new Furniture(
                    "TEST03", "Large Table", "Table",
                    8, 8, 5000);

            testPrediction(
                    engine,
                    "TEST 3 - Floor Area Limit",
                    largeTable,
                    10, 10, 9,
                    40, 20000);

            System.out.println("\n==================================");
            System.out.println("TESTING COMPLETED");
            System.out.println("==================================");

        } catch (Exception e) {

            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testPrediction(
            FurniturePredictionEngine engine,
            String testName,
            Furniture furniture,
            double roomLength,
            double roomWidth,
            double roomHeight,
            double occupiedArea,
            double remainingBudget) throws Exception {

        Prediction result = engine.predict(
                roomLength,
                roomWidth,
                roomHeight,
                occupiedArea,
                remainingBudget,
                furniture,
                false,
                false);

        System.out.println("\n" + testName);
        System.out.println("----------------------------------");
        System.out.println("Furniture: " + furniture.getName());
        System.out.println("Prediction: " + result.getMessage());

        if (result.isRuleBasedDecision()) {

            System.out.println("Decision source: Mandatory Java rule");
            System.out.println("Reason: " + result.getReason());

        } else {

            System.out.printf(
                    "ML confidence: %.2f%%%n",
                    result.getConfidence());
        }
    }
}
