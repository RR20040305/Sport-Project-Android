package ru.mirea.sport.android.model;

public class FacilityRequest {
    public String name;
    public String description;
    public boolean active;
    public double pricePerHour;

    public FacilityRequest(String name, String description, boolean active, double pricePerHour) {
        this.name = name;
        this.description = description;
        this.active = active;
        this.pricePerHour = pricePerHour;
    }
}