package com.adomlogistics.repo;

import com.adomlogistics.ds.*;
import com.adomlogistics.model.Vehicle;

import java.time.LocalDate;
import java.util.Comparator;

public class VehicleRepository {
    private final CustomHashMap<String, Vehicle> byReg = new CustomHashMap<>();
    private final BinarySearchTree<Vehicle> byMileage = new BinarySearchTree<>(Comparator.comparingLong(v -> v.mileage));
    private final MinHeap<Vehicle> maintenanceHeap = new MinHeap<>((a, b) ->
            Long.compare(a.mileage - a.lastServiceMileage, b.mileage - b.lastServiceMileage));

    public void indexVehicle(Vehicle v) {
        byReg.put(v.regNo, v);
        byMileage.insert(v);
        maintenanceHeap.push(v);
    }

    public Vehicle getByReg(String reg) { return byReg.get(reg); }

    public boolean add(Vehicle v) {
        if (byReg.get(v.regNo) != null) return false;
        indexVehicle(v);
        return true;
    }

    public Vehicle remove(String reg) {
        // For simplicity: remove from byReg; maintenanceHeap won't support random delete -> rebuild lazily when popped invalid
        return byReg.remove(reg);
    }

    public void forEach(CustomHashMap.Visitor<String, Vehicle> v) { byReg.forEach(v); }

    public CustomArrayList<Vehicle> allVehicles() {
        CustomArrayList<Vehicle> list = new CustomArrayList<>();
        byReg.forEach((k, v) -> list.add(v));
        return list;
    }

    public Vehicle nextDueMaintenance() {
        while (!maintenanceHeap.isEmpty()) {
            Vehicle v = maintenanceHeap.peek();
            Vehicle current = byReg.get(v.regNo);
            if (current == null) { maintenanceHeap.pop(); continue; }
            // return current top
            return v;
        }
        return null;
    }

    public void pushMaintenanceRecalculate(Vehicle v) {
        // push again after update (heap duplicates possible; lazy skip on pop if outdated)
        maintenanceHeap.push(v);
    }

    public void updateService(String reg, long odometer, LocalDate date) {
        Vehicle v = byReg.get(reg);
        if (v == null) return;
        v.lastServiceMileage = odometer;
        v.lastServiceDate = date;
        pushMaintenanceRecalculate(v);
    }
}
