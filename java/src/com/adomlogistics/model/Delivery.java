package com.adomlogistics.model;

import java.time.LocalDateTime;

public class Delivery {
    public String packageId;
    public String origin;
    public String destination;
    public String vehicleReg; // assigned
    public String driverId; // assigned
    public LocalDateTime eta;
    public String status; // Pending, InTransit, Delivered, Delayed, Rerouted
    public String routeNote; // optional

    public Delivery() {}

    public Delivery(String packageId, String origin, String destination, String vehicleReg,
                    String driverId, LocalDateTime eta, String status, String routeNote) {
        this.packageId = packageId; this.origin = origin; this.destination = destination;
        this.vehicleReg = vehicleReg; this.driverId = driverId; this.eta = eta; this.status = status;
        this.routeNote = routeNote;
    }

    @Override
    public String toString() {
        return packageId + " " + origin + "->" + destination + " vehicle=" + vehicleReg + " driver=" + driverId
                + " eta=" + eta + " status=" + status + (routeNote != null && !routeNote.isEmpty() ? " note=" + routeNote : "");
    }
}
