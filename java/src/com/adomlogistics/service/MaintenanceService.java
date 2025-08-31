package com.adomlogistics.service;

import com.adomlogistics.model.MaintenanceRecord;
import com.adomlogistics.repo.MaintenanceRepository;
import com.adomlogistics.repo.VehicleRepository;

import java.time.LocalDate;

public class MaintenanceService {
    private final VehicleRepository vehicles;
    private final MaintenanceRepository maintenance;

    public MaintenanceService(VehicleRepository vehicles, MaintenanceRepository maintenance) {
        this.vehicles = vehicles; this.maintenance = maintenance;
    }

    public void recordService(String reg, long odometer, String[] partNames, double[] partCosts, String notes) {
        MaintenanceRecord mr = new MaintenanceRecord(reg, LocalDate.now(), odometer, notes);
        for (int i = 0; i < partNames.length; i++) {
            mr.partsCosts.put(partNames[i], partCosts[i]);
        }
        maintenance.add(mr);
        vehicles.updateService(reg, odometer, mr.date);
    }
}
