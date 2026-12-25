
package com.roomlensar.models;

public class Furniture {

    private String id;
    private String name;
    private String category;

    private double width;
    private double depth;

    private double price;
    private int quantity;

    public Furniture(
            String id,
            String name,
            String category,
            double width,
            double depth,
            double price) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.width = width;
        this.depth = depth;
        this.price = price;
        this.quantity = 1;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getWidth() {
        return width;
    }

    public double getDepth() {
        return depth;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException(
                "Quantity must be at least 1."
            );
        }

        this.quantity = quantity;
    }

    public double getTotalPrice() {
        return price * quantity;
    }

    public double getArea() {
        return width * depth;
    }

    @Override
    public String toString() {
        return name + " - ₹" + String.format("%.0f", price);
    }
}
