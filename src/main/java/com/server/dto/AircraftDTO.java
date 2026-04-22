package com.server.dto;

public class AircraftDTO {

    private final AircraftType type;
    private final String model;
    private final double range;
    private final double capacity;
    private final int year;
    private final double price;

    public AircraftDTO(AircraftType type,
                       String model,
                       double range,
                       double capacity,
                       int year,
                       double price) {
        this.type = type;
        this.model = model;
        this.range = range;
        this.capacity = capacity;
        this.year = year;
        this.price = price;
    }

    public AircraftType getType() { return type; }
    public String getModel() { return model; }
    public double getRange() { return range; }
    public double getCapacity() { return capacity; }
    public int getYear() { return year; }
    public double getPrice() { return price; }
}