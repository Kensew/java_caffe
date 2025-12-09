package com.restoworks.model;

import java.util.Date;
import java.util.List;

public class Order {
    private String id;
    private String tableId;
    private int tableNumber;
    private String waiterId;
    private String waiterName;
    private String customerName; // имя клиента (опционально)
    private List<OrderItem> items;
    private String status; // "active", "closed", "cancelled"
    private Date createdAt;
    private Date updatedAt;
    private String notes; // общие примечания к заказу

    // Конструкторы
    public Order() {
        this.status = "active";
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    public Order(String tableId, int tableNumber, String waiterId, String waiterName) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.waiterId = waiterId;
        this.waiterName = waiterName;
        this.status = "active";
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTableId() { return tableId; }
    public void setTableId(String tableId) { this.tableId = tableId; }

    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }

    public String getWaiterId() { return waiterId; }
    public void setWaiterId(String waiterId) { this.waiterId = waiterId; }

    public String getWaiterName() { return waiterName; }
    public void setWaiterName(String waiterName) { this.waiterName = waiterName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) {
        this.items = items;
        this.updatedAt = new Date();
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = new Date();
    }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // Методы для работы с заказом
    public double getTotalAmount() {
        if (items == null) return 0.0;
        return items.stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();
    }

    public int getTotalItems() {
        if (items == null) return 0;
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    public void addItem(OrderItem item) {
        this.items.add(item);
        this.updatedAt = new Date();
    }

    public void removeItem(OrderItem item) {
        this.items.remove(item);
        this.updatedAt = new Date();
    }

    @Override
    public String toString() {
        return "Заказ №" + id.substring(0, 8) + " - Стол " + tableNumber +
                " (" + getTotalAmount() + " руб.)";
    }
}
