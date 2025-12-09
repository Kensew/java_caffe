package com.restoworks.model;

public class MenuItem {
    private String id;
    private String name;
    private String category; // "Закуски", "Супы", "Горячее", "Напитки", "Десерты"
    private double price;
    private boolean available;

    // Конструкторы
    public MenuItem() {
        this.available = true;
    }

    public MenuItem(String name, String category, double price) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.available = true;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return name + " - " + price + " руб.";
    }
}
