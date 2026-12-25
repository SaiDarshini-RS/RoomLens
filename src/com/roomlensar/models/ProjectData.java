
package com.roomlensar.models;

import java.util.ArrayList;

public class ProjectData {

    private String projectName;

    private double roomLength;
    private double roomWidth;
    private double roomHeight;

    private double doorWidth;
    private double doorHeight;
    private String doorWall = "Bottom";
    private double doorOffset = 0;

    private double windowWidth;
    private double windowHeight;
    private String windowWall = "Top";
    private double windowOffset = 0;

    private String imagePath;

    private ArrayList<Furniture> furniture;
    private ArrayList<FurniturePlacement> placements;

    // Required by Gson
    public ProjectData() {
        furniture = new ArrayList<>();
        placements = new ArrayList<>();
    }

    public ProjectData(String projectName, Room room,
                       ArrayList<Furniture> furniture) {

        this.projectName = projectName;

        this.roomLength = room.getLength();
        this.roomWidth = room.getWidth();
        this.roomHeight = room.getHeight();

        this.doorWidth = room.getDoorWidth();
        this.doorHeight = room.getDoorHeight();
        this.doorWall = room.getDoorWall();
        this.doorOffset = room.getDoorOffset();

        this.windowWidth = room.getWindowWidth();
        this.windowHeight = room.getWindowHeight();
        this.windowWall = room.getWindowWall();
        this.windowOffset = room.getWindowOffset();

        this.imagePath = room.getImagePath();

        this.furniture = furniture == null
                ? new ArrayList<>() : new ArrayList<>(furniture);

        this.placements = new ArrayList<>();
    }

    public String getProjectName() {
        return projectName;
    }

    public double getRoomLength() {
        return roomLength;
    }

    public double getRoomWidth() {
        return roomWidth;
    }

    public double getRoomHeight() {
        return roomHeight;
    }

    public double getDoorWidth() {
        return doorWidth;
    }

    public double getDoorHeight() {
        return doorHeight;
    }

    public String getDoorWall() {
        return doorWall == null ? "Bottom" : doorWall;
    }

    public double getDoorOffset() {
        return doorOffset;
    }

    public double getWindowWidth() {
        return windowWidth;
    }

    public double getWindowHeight() {
        return windowHeight;
    }

    public String getWindowWall() {
        return windowWall == null ? "Top" : windowWall;
    }

    public double getWindowOffset() {
        return windowOffset;
    }

    public String getImagePath() {
        return imagePath;
    }

    public ArrayList<Furniture> getFurniture() {
        return furniture;
    }

    public ArrayList<FurniturePlacement> getPlacements() {
        return placements;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public void setFurniture(ArrayList<Furniture> furniture) {
        this.furniture = furniture == null
                ? new ArrayList<>() : new ArrayList<>(furniture);
    }

    public void setPlacements(ArrayList<FurniturePlacement> placements) {
        this.placements = placements == null
                ? new ArrayList<>() : new ArrayList<>(placements);
    }

    public Room createRoom() {

        Room room = new Room(
                roomLength,
                roomWidth,
                roomHeight,
                doorWidth,
                doorHeight,
                windowWidth,
                windowHeight,
                imagePath
        );

        room.setDoorPosition(getDoorWall(), doorOffset);
        room.setWindowPosition(getWindowWall(), windowOffset);

        return room;
    }
}
