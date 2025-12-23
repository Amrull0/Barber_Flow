package org.example.barobaro.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Barber {
    private int id;
    private String firstName;
    private String lastName;
    private String specialization;
    private boolean isActive;

    public Barber() {
        this.isActive = true;
    }

    public Barber(String firstName, String lastName, String specialization) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialization = specialization;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public String getFullName() {
        return lastName + " " + firstName;
    }

    @Override
    public String toString() {
        return getFullName() + " - " + specialization;
    }
    public StringProperty fullNameProperty() {
        return new SimpleStringProperty(getFullName());
    }
}