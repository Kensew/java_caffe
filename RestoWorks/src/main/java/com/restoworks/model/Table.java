package com.restoworks.model;

public class Table {
    private String id;
    private int number;
    private int capacity; // количество мест
    private String status; // "free", "occupied", "reserved"
    private int x; // координата X на карте зала
    private int y; // координата Y на карте зала

    // Конструкторы
    public Table() {
        this.status = "free";
    }

    public Table(int number, int capacity, int x, int y) {
        this.number = number;
        this.capacity = capacity;
        this.status = "free";
        this.x = x;
        this.y = y;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public String getStatusColor() {
        return switch(status) {
            case "free" -> "GREEN";
            case "occupied" -> "RED";
            case "reserved" -> "YELLOW";
            default -> "GRAY";
        };
    }

    @Override
    public String toString() {
        return "Стол №" + number + " (" + capacity + " мест) - " + status;
    }
}
