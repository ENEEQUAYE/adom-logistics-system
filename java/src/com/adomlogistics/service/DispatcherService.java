package com.adomlogistics.service;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.model.Delivery;
import com.adomlogistics.model.Driver;
import com.adomlogistics.model.Vehicle;
import com.adomlogistics.repo.DriverRepository;
import com.adomlogistics.repo.VehicleRepository;

public class DispatcherService {
    private final DriverRepository drivers;
    private final VehicleRepository vehicles;

    public DispatcherService(DriverRepository drivers, VehicleRepository vehicles) {
        this.drivers = drivers; this.vehicles = vehicles;
    }

    // Assign by proximity (homeBase == origin) then highest experience overall fallback
    public Driver pickDriverFor(Delivery d) {
        CustomArrayList<Driver> all = drivers.allDrivers();
        Driver bestNear = null;
        for (Driver dr : all) {
            if (dr.available && d.origin.equalsIgnoreCase(dr.homeBase)) {
                if (bestNear == null || dr.experienceYears > bestNear.experienceYears) bestNear = dr;
            }
        }
        if (bestNear != null) {
            drivers.setAvailability(bestNear.id, false);
            return bestNear;
        }
        // fallback: highest experience among available
        Driver best = null;
        for (Driver dr : all) {
            if (dr.available && (best == null || dr.experienceYears > best.experienceYears)) {
                best = dr;
            }
        }
        if (best != null) {
            drivers.setAvailability(best.id, false);
        }
        return best;
    }

    // Simplistic vehicle pick: lowest mileage vehicle of requested type or any if none
    public Vehicle pickVehicleFor(String type) {
        CustomArrayList<Vehicle> all = vehicles.allVehicles();
        Vehicle best = null;
        for (Vehicle v : all) {
            if (type == null || type.isEmpty() || v.type.equalsIgnoreCase(type)) {
                if (best == null || v.mileage < best.mileage) best = v;
            }
        }
        return best;
    }
}
