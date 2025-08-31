package com.adomlogistics.service;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.model.Vehicle;
import com.adomlogistics.repo.VehicleRepository;
import com.adomlogistics.util.Sorters;

import java.util.Comparator;

public class ReportService {
    private final VehicleRepository vehicles;
    public ReportService(VehicleRepository vehicles) { this.vehicles = vehicles; }

    public static class FuelStats {
        public double mean;
        public double stddev;
        public double upperBound; // mean + 1.5*std
    }

    public FuelStats computeFuelStats() {
        CustomArrayList<Vehicle> all = vehicles.allVehicles();
        int n = all.size();
        double sum = 0;
        for (Vehicle v : all) sum += v.fuelLPer100km;
        double mean = n == 0 ? 0 : sum / n;
        double varSum = 0;
        for (Vehicle v : all) varSum += (v.fuelLPer100km - mean) * (v.fuelLPer100km - mean);
        double std = n <= 1 ? 0 : Math.sqrt(varSum / (n - 1));
        FuelStats fs = new FuelStats();
        fs.mean = mean; fs.stddev = std; fs.upperBound = mean + 1.5 * std;
        return fs;
    }

    public CustomArrayList<Vehicle> sortedByFuelAscending(String algorithm) {
        CustomArrayList<Vehicle> list = vehicles.allVehicles();
        Comparator<Vehicle> cmp = Comparator.comparingDouble(v -> v.fuelLPer100km);
        switch ((algorithm == null ? "" : algorithm).toLowerCase()) {
            case "insertion": Sorters.insertionSort(list, cmp); break;
            case "quick": Sorters.quickSort(list, cmp); break;
            default: Sorters.mergeSort(list, cmp); break;
        }
        return list;
    }

    public CustomArrayList<Vehicle> sortedByMileage(String algorithm) {
        CustomArrayList<Vehicle> list = vehicles.allVehicles();
        Comparator<Vehicle> cmp = Comparator.comparingLong(v -> v.mileage);
        switch ((algorithm == null ? "" : algorithm).toLowerCase()) {
            case "insertion": Sorters.insertionSort(list, cmp); break;
            case "quick": Sorters.quickSort(list, cmp); break;
            default: Sorters.mergeSort(list, cmp); break;
        }
        return list;
    }
}
