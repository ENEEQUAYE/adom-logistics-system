package com.adomlogistics.service;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.model.Vehicle;
import com.adomlogistics.repo.VehicleRepository;
import com.adomlogistics.util.BinarySearch;
import com.adomlogistics.util.Sorters;
import java.util.Comparator;

public class SearchService {
    private final VehicleRepository vehicles;
    public SearchService(VehicleRepository vehicles) { this.vehicles = vehicles; }

    public Vehicle binarySearchByReg(String regNo) {
        CustomArrayList<Vehicle> arr = vehicles.allVehicles();
        Comparator<Vehicle> byReg = Comparator.comparing(v -> v.regNo);
        Sorters.mergeSort(arr, byReg);
    Vehicle key = new Vehicle();
    key.regNo = regNo;
    int idx = BinarySearch.indexOf(arr, key, byReg);
        if (idx >= 0) return arr.get(idx);
        return null;
    }

    // Helper wrapper to compare with Vehicle by reg
    private Vehicle extract(Object o) {
        if (o instanceof Vehicle) return (Vehicle) o;
        if (o instanceof VehicleKey) {
            Vehicle v = new Vehicle();
            v.regNo = ((VehicleKey) o).reg;
            return v;
        }
        return null;
    }
    private static class VehicleKey {
        String reg;
        VehicleKey(String reg) { this.reg = reg; }
    }
}
