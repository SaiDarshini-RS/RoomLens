
package com.roomlensar.engine;

import java.io.File;
import java.io.IOException;

import com.roomlensar.models.Furniture;

import weka.classifiers.Classifier;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.SerializationHelper;

public class FurniturePredictionEngine {

    private static final String MODEL_PATH =
            "models/roomlens_furniture_model.model";

    private static final String HEADER_PATH =
            "models/roomlens_furniture_header.model";

    private final Classifier model;
    private final Instances header;

    public FurniturePredictionEngine() throws Exception {

        if (!new File(MODEL_PATH).exists()) {
            throw new IOException("ML model not found: " + MODEL_PATH);
        }

        if (!new File(HEADER_PATH).exists()) {
            throw new IOException("ML header not found: " + HEADER_PATH);
        }

        model = (Classifier) SerializationHelper.read(MODEL_PATH);
        header = (Instances) SerializationHelper.read(HEADER_PATH);

        if (header.classIndex() < 0) {
            header.setClassIndex(header.numAttributes() - 1);
        }
    }

    public Prediction predict(
            double roomLengthFt,
            double roomWidthFt,
            double roomHeightFt,
            double occupiedFloorAreaSqft,
            double budgetRemainingInr,
            Furniture candidate,
            boolean rotated,
            boolean categoryAlreadyPresent) throws Exception {

        if (candidate == null) {
            throw new IllegalArgumentException("Furniture cannot be null.");
        }

        if (roomLengthFt <= 0 || roomWidthFt <= 0
                || roomHeightFt <= 0) {
            throw new IllegalArgumentException(
                    "Room dimensions must be greater than zero.");
        }

        if (occupiedFloorAreaSqft < 0 || budgetRemainingInr < 0) {
            throw new IllegalArgumentException(
                    "Occupied area and remaining budget cannot be negative.");
        }

        double furnitureWidth = candidate.getWidth();
        double furnitureDepth = candidate.getDepth();
        double furniturePrice = candidate.getPrice();

        if (furnitureWidth <= 0 || furnitureDepth <= 0
                || furniturePrice < 0) {
            throw new IllegalArgumentException(
                    "Invalid furniture dimensions or price.");
        }

        // RULE 1: Check whether furniture fits inside the room.
        double effectiveWidth = rotated
                ? furnitureDepth : furnitureWidth;

        double effectiveDepth = rotated
                ? furnitureWidth : furnitureDepth;

        if (effectiveWidth > roomLengthFt
                || effectiveDepth > roomWidthFt) {

            return rejected(
                    "Furniture dimensions exceed the available room dimensions.");
        }

        // RULE 2: Check remaining budget.
        if (furniturePrice > budgetRemainingInr) {

            return rejected(
                    "Furniture price exceeds the remaining budget.");
        }

        // RULE 3: Check the maximum 70% floor-area limit.
        double roomArea = roomLengthFt * roomWidthFt;

        double newOccupiedArea =
                occupiedFloorAreaSqft
                + furnitureWidth * furnitureDepth;

        double utilization = newOccupiedArea / roomArea;

        if (utilization > 0.70) {

            return rejected(
                    String.format(
                            "Floor-area limit exceeded. Utilization: %.2f%%",
                            utilization * 100));
        }

        // All mandatory rules passed. Continue with Random Forest.
        String category = normalizeCategory(
                candidate.getCategory(), candidate.getName());

        Instance instance = new DenseInstance(header.numAttributes());
        instance.setDataset(header);

        setNumeric(instance, "room_length_ft", roomLengthFt);
        setNumeric(instance, "room_width_ft", roomWidthFt);
        setNumeric(instance, "room_height_ft", roomHeightFt);
        setNumeric(instance, "occupied_floor_area_sqft",
                occupiedFloorAreaSqft);
        setNumeric(instance, "budget_remaining_inr",
                budgetRemainingInr);

        setNominal(instance, "candidate_category", category);

        setNumeric(instance, "candidate_width_ft", furnitureWidth);
        setNumeric(instance, "candidate_depth_ft", furnitureDepth);
        setNumeric(instance, "candidate_price_inr", furniturePrice);

        setNumeric(instance, "candidate_rotated", rotated ? 1 : 0);
        setNumeric(instance, "category_already_present",
                categoryAlreadyPresent ? 1 : 0);

        instance.setMissing(header.classIndex());

        double[] probabilities =
                model.distributionForInstance(instance);

        int predictedIndex =
                (int) model.classifyInstance(instance);

        String predictedClass =
                header.classAttribute().value(predictedIndex);

        double confidence =
                probabilities[predictedIndex] * 100.0;

        return new Prediction(
                "1".equals(predictedClass),
                confidence,
                predictedClass,
                false,
                "All mandatory rules passed.");
    }

    private Prediction rejected(String reason) {

        return new Prediction(
                false,
                -1,
                "0",
                true,
                reason);
    }

    private void setNumeric(
            Instance instance, String attributeName, double value) {

        int index = header.attribute(attributeName).index();
        instance.setValue(index, value);
    }

    private void setNominal(
            Instance instance, String attributeName, String value) {

        int index = header.attribute(attributeName).index();

        if (header.attribute(index).indexOfValue(value) < 0) {
            throw new IllegalArgumentException(
                    "Unknown furniture category: " + value);
        }

        instance.setValue(index, value);
    }

    private String normalizeCategory(String category, String name) {

        String value = ((category == null ? "" : category) + " "
                + (name == null ? "" : name)).toLowerCase();

        if (value.contains("bed")) return "Bed";

        if (value.contains("sofa") || value.contains("couch")) {
            return "Sofa";
        }

        if (value.contains("wardrobe")) return "Wardrobe";

        if (value.contains("chair")) return "Chair";

        if (value.contains("desk") || value.contains("study")) {
            return "Desk";
        }

        if (value.contains("table")) return "Table";

        if (value.contains("cabinet") || value.contains("tv unit")) {
            return "Cabinet";
        }

        if (value.contains("shelf") || value.contains("storage")) {
            return "Shelf";
        }

        throw new IllegalArgumentException(
                "Cannot map furniture category: " + category + " / " + name);
    }

    public static class Prediction {

        private final boolean suitable;
        private final double confidence;
        private final String predictedClass;
        private final boolean ruleBasedDecision;
        private final String reason;

        public Prediction(
                boolean suitable,
                double confidence,
                String predictedClass,
                boolean ruleBasedDecision,
                String reason) {

            this.suitable = suitable;
            this.confidence = confidence;
            this.predictedClass = predictedClass;
            this.ruleBasedDecision = ruleBasedDecision;
            this.reason = reason;
        }

        public boolean isSuitable() {
            return suitable;
        }

        public double getConfidence() {
            return confidence;
        }

        public String getPredictedClass() {
            return predictedClass;
        }

        public boolean isRuleBasedDecision() {
            return ruleBasedDecision;
        }

        public String getReason() {
            return reason;
        }

        public String getMessage() {

            if (suitable) {
                return "ML prediction: Suitable";
            }

            if (ruleBasedDecision) {
                return "Rejected by mandatory rule";
            }

            return "ML prediction: Not suitable";
        }
    }
}
