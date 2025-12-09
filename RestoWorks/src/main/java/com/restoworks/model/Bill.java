package com.restoworks.model;

import java.util.Date;

public class Bill {
    private String id;
    private String orderId;
    private double totalAmount;
    private double discount; // скидка в рублях
    private double finalAmount;
    private String paymentMethod; // "cash", "card", "split"
    private String paymentStatus; // "pending", "paid", "cancelled"
    private Date paidAt;
    private String waiterId;
    private String notes;
    private Date createdAt;
    private Date updatedAt;

    // Конструкторы
    public Bill() {
        this.paymentStatus = "pending";
        this.discount = 0.0;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    public Bill(String orderId, double totalAmount, String waiterId) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.waiterId = waiterId;
        this.paymentStatus = "pending";
        this.discount = 0.0;
        this.createdAt = new Date();
        this.updatedAt = new Date();
        calculateFinalAmount();
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        calculateFinalAmount();
    }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) {
        this.discount = discount;
        calculateFinalAmount();
    }

    public double getFinalAmount() { return finalAmount; }
    public void setFinalAmount(double finalAmount) { this.finalAmount = finalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Date getPaidAt() { return paidAt; }
    public void setPaidAt(Date paidAt) { this.paidAt = paidAt; }

    public String getWaiterId() { return waiterId; }
    public void setWaiterId(String waiterId) { this.waiterId = waiterId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    // Вспомогательные методы
    private void calculateFinalAmount() {
        this.finalAmount = totalAmount - discount;
        if (finalAmount < 0) finalAmount = 0;
    }

    public void markAsPaid(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "paid";
        this.paidAt = new Date();
        this.updatedAt = new Date();
    }

    @Override
    public String toString() {
        return "Чек #" + (id != null && id.length() > 8 ? id.substring(0, 8) : id) +
                " - " + finalAmount + " руб.";
    }
}