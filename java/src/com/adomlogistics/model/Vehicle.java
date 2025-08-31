package com.adomlogistics.model;

import java.time.LocalDate;

public class Vehicle {
    public String regNo;
    public String type; // Truck, Van, etc.
    public long mileage;
    public double fuelLPer100km;
    public String driverId; // nullable if unassigned
    public long lastServiceMileage;
    public LocalDate lastServiceDate;

    public Vehicle() {}

    public Vehicle(String regNo, String type, long mileage, double fuelLPer100km,
                   String driverId, long lastServiceMileage, LocalDate lastServiceDate) {
        this.regNo = regNo; this.type = type; this.mileage = mileage; this.fuelLPer100km = fuelLPer100km;
        this.driverId = driverId; this.lastServiceMileage = lastServiceMileage; this.lastServiceDate = lastServiceDate;
    }

    @Override
    public String toString() {
        return regNo + " [" + type + "] mileage=" + mileage + " fuel=" + fuelLPer100km + " L/100km"
                + " driver=" + (driverId == null || driverId.isEmpty() ? "None" : driverId)
                + " lastService@" + lastServiceMileage + " (" + lastServiceDate + ")";
    }
}
