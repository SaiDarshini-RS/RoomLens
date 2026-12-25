
package com.roomlensar.models;

public class Room {

    private double length;
    private double width;
    private double height;

    private double doorWidth;
    private double doorHeight;

    private double windowWidth;
    private double windowHeight;

    private String imagePath;

    // Door position information
    private String doorWall = "Bottom";
    private double doorOffset = 0;

    // Window position information
    private String windowWall = "Top";
    private double windowOffset = 0;

    public Room(double length, double width, double height,
                double doorWidth, double doorHeight,
                double windowWidth, double windowHeight,
                String imagePath) {

        this.length = length;
        this.width = width;
        this.height = height;

        this.doorWidth = doorWidth;
        this.doorHeight = doorHeight;

        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;

        this.imagePath = imagePath;
    }

    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getDoorWidth() {
        return doorWidth;
    }

    public double getDoorHeight() {
        return doorHeight;
    }

    public double getWindowWidth() {
        return windowWidth;
    }

    public double getWindowHeight() {
        return windowHeight;
    }

    public String getImagePath() {
        return imagePath;
    }

    // Door wall and position

    public String getDoorWall() {
        return doorWall == null ? "Bottom" : doorWall;
    }

    public void setDoorWall(String doorWall) {
        this.doorWall = doorWall;
    }

    public double getDoorOffset() {
        return doorOffset;
    }

    public void setDoorOffset(double doorOffset) {
        this.doorOffset = doorOffset;
    }

    public void setDoorPosition(String wall, double offset) {
        this.doorWall = wall;
        this.doorOffset = offset;
    }

    // Window wall and position

    public String getWindowWall() {
        return windowWall == null ? "Top" : windowWall;
    }

    public void setWindowWall(String windowWall) {
        this.windowWall = windowWall;
    }

    public double getWindowOffset() {
        return windowOffset;
    }

    public void setWindowOffset(double windowOffset) {
        this.windowOffset = windowOffset;
    }

    public void setWindowPosition(String wall, double offset) {
        this.windowWall = wall;
        this.windowOffset = offset;
    }

    // Room calculations

    public double calculateArea() {
        return length * width;
    }

    public double calculateVolume() {
        return length * width * height;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
