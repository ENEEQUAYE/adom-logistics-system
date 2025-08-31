package com.adomlogistics.repo;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.ds.CustomHashMap;
import com.adomlogistics.ds.CustomQueue;
import com.adomlogistics.model.Driver;

public class DriverRepository {
    private final CustomHashMap<String, Driver> byId = new CustomHashMap<>();
    private final CustomQueue<Driver> availability = new CustomQueue<>();

    public void add(Driver d) {
        byId.put(d.id, d);
        if (d.available) availability.enqueue(d);
    }

    public Driver get(String id) { return byId.get(id); }

    public void setAvailability(String id, boolean avail) {
        Driver d = byId.get(id);
        if (d == null) return;
        d.available = avail;
        if (avail) availability.enqueue(d);
    }

    public Driver pollAvailable() {
        while (!availability.isEmpty()) {
            Driver d = availability.dequeue();
            Driver current = byId.get(d.id);
            if (current != null && current.available) {
                current.available = false;
                return current;
            }
        }
        return null;
    }

    public CustomArrayList<Driver> allDrivers() {
        CustomArrayList<Driver> list = new CustomArrayList<>();
        byId.forEach((k, v) -> list.add(v));
        return list;
    }
}
