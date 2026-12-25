
package com.roomlensar.engine;

import java.io.File;
import java.io.IOException;
import java.util.Random;

import weka.classifiers.Evaluation;
import weka.classifiers.trees.RandomForest;
import weka.core.Instances;
import weka.core.SerializationHelper;
import weka.core.converters.CSVLoader;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.NumericToNominal;
import weka.filters.unsupervised.attribute.StringToNominal;

public class FurnitureModelTrainer {

    private static final String DATASET =
            "data/roomlens_training_dataset.csv";

    private static final String MODEL =
            "models/roomlens_furniture_model.model";

    private static final String HEADER =
            "models/roomlens_furniture_header.model";

    public static void main(String[] args) {

        try {
            trainModel();
        } catch (Exception e) {
            System.err.println("Training failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void trainModel() throws Exception {

        File datasetFile = new File(DATASET);

        if (!datasetFile.exists()) {
            throw new IOException("Training CSV file not found: "
                    + datasetFile.getAbsolutePath());
        }

        System.out.println("Loading RoomLens dataset...");

        CSVLoader loader = new CSVLoader();
        loader.setSource(datasetFile);

        Instances data = loader.getDataSet();

        if (data == null || data.numInstances() < 20) {
            throw new IOException("Dataset is empty or too small.");
        }

        // Convert furniture category strings to nominal attributes.
        StringToNominal categoryConverter = new StringToNominal();
        categoryConverter.setAttributeRange("6");
        categoryConverter.setInputFormat(data);
        data = Filter.useFilter(data, categoryConverter);

        // Convert target column into nominal classes.
        data.setClassIndex(data.numAttributes() - 1);

        NumericToNominal targetConverter = new NumericToNominal();
        targetConverter.setAttributeIndices("last");
        targetConverter.setInputFormat(data);
        data = Filter.useFilter(data, targetConverter);

        data.setClassIndex(data.numAttributes() - 1);

        if (!data.classAttribute().isNominal()
                || data.numClasses() < 2) {
            throw new IOException(
                    "Target must contain both class labels 0 and 1.");
        }

        // Randomize dataset before splitting.
        data.randomize(new Random(42));

        int trainingSize =
                (int) (data.numInstances() * 0.80);

        Instances trainingData =
                new Instances(data, 0, trainingSize);

        Instances testingData =
                new Instances(data, trainingSize,
                        data.numInstances() - trainingSize);

        System.out.println("Training examples: "
                + trainingData.numInstances());

        System.out.println("Testing examples: "
                + testingData.numInstances());

        System.out.println("Training Random Forest...");

        RandomForest forest = new RandomForest();

        forest.setNumIterations(150);
        forest.setSeed(42);

        forest.buildClassifier(trainingData);

        // Evaluate model using unseen test rows.
        Evaluation evaluation = new Evaluation(trainingData);

        evaluation.evaluateModel(forest, testingData);

        System.out.println("\n===== ROOMLENS ML RESULTS =====");

        System.out.printf(
                "Accuracy: %.2f%%%n",
                evaluation.pctCorrect());

        System.out.println(evaluation.toSummaryString());

        System.out.println(evaluation.toMatrixString());

        // Save trained model.
        File modelFolder = new File("models");

        if (!modelFolder.exists() && !modelFolder.mkdirs()) {
            throw new IOException("Could not create models folder.");
        }

        SerializationHelper.write(MODEL, forest);

        // Save header for future prediction input preparation.
        Instances header = new Instances(trainingData, 0);

        SerializationHelper.write(HEADER, header);

        System.out.println("\nModel saved successfully!");
        System.out.println("Model: " + MODEL);
        System.out.println("Header: " + HEADER);
    }
}
