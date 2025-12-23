package org.example.barobaro.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.Duration;

public class Service {
    private int id;
    private String name;
    private double price;
    private int durationMinutes; // длительность в минутах
    private String description;

    public Service() {}

    public Service(String name, double price, int durationMinutes) {
        this.name = name;
        this.price = price;
        this.durationMinutes = durationMinutes;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Duration getDuration() {
        return Duration.ofMinutes(durationMinutes);
    }

    public String getFormattedPrice() {
        return String.format("%.2f руб.", price);
    }

    public String getFormattedDuration() {
        int hours = durationMinutes / 60;
        int minutes = durationMinutes % 60;
        if (hours > 0) {
            return hours + " ч " + minutes + " мин";
        }
        return minutes + " мин";
    }

    @Override
    public String toString() {
        return name + " - " + getFormattedPrice() + " (" + getFormattedDuration() + ")";
    }
    public StringProperty nameProperty() {
        return new SimpleStringProperty(name);
    }
}