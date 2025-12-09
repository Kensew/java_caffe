package com.restoworks.model;

public class OrderItem {
    private String id;
    private String menuItemId;
    private String menuItemName;
    private int quantity;
    private double price;
    private String notes; // примечания к блюду

    // Конструкторы
    public OrderItem() {
        this.quantity = 1;
    }

    public OrderItem(String menuItemId, String menuItemName, double price) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.price = price;
        this.quantity = 1;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMenuItemId() { return menuItemId; }
    public void setMenuItemId(String menuItemId) { this.menuItemId = menuItemId; }

    public String getMenuItemName() { return menuItemName; }
    public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getTotalPrice() {
        return quantity * price;
    }

    @Override
    public String toString() {
        return quantity + "x " + menuItemName + " (" + getTotalPrice() + " руб.)";
    }
}
