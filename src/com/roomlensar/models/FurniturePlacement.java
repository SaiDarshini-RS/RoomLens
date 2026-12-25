package com.roomlensar.models;

public class FurniturePlacement {

    private Furniture furniture;
    private double x;
    private double y;
    private boolean rotated;

    // Required for JSON loading
    public FurniturePlacement() {
    }

    public FurniturePlacement(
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
}