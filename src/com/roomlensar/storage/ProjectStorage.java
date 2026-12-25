
package com.roomlensar.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.roomlensar.models.ProjectData;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ProjectStorage {

    private static final Gson gson =
            new GsonBuilder().setPrettyPrinting().create();

    public static void saveProject(
            ProjectData project,
            String filePath) throws IOException {

        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(project, writer);
        }
    }

    public static ProjectData loadProject(
            String filePath) throws IOException {

        try (FileReader reader = new FileReader(filePath)) {

            ProjectData project =
                    gson.fromJson(reader, ProjectData.class);

            if (project == null) {
                throw new IOException("Invalid or empty project file.");
            }

            return project;
        }
    }
}

