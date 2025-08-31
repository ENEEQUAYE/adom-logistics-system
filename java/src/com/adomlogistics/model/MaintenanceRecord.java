package com.adomlogistics.model;

import com.adomlogistics.ds.CustomHashMap;

import java.time.LocalDate;

public class MaintenanceRecord {
    public String vehicleReg;
    public LocalDate date;
    public long odometer;
    public CustomHashMap<String, Double> partsCosts = new CustomHashMap<>();
    public String notes;

    public MaintenanceRecord() {}

    public MaintenanceRecord(String vehicleReg, LocalDate date, long odometer, String notes) {
        this.vehicleReg = vehicleReg; this.date = date; this.odometer = odometer; this.notes = notes;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        partsCosts.forEach((k, v) -> sb.append(k).append(":").append(v).append("|"));
        String parts = sb.length() > 0 ? sb.substring(0, sb.length()-1) : "";
        return vehicleReg + " @" + odometer + " on " + date + " parts[" + parts + "] " + (notes == null ? "" : notes);
    }
}
