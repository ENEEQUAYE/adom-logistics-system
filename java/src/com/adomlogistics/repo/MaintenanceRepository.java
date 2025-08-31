package com.adomlogistics.repo;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.ds.CustomHashMap;
import com.adomlogistics.model.MaintenanceRecord;

public class MaintenanceRepository {
    private final CustomArrayList<MaintenanceRecord> records = new CustomArrayList<>();

    public void add(MaintenanceRecord m) { records.add(m); }
    public CustomArrayList<MaintenanceRecord> all() { return records; }

    public CustomArrayList<MaintenanceRecord> forVehicle(String reg) {
        CustomArrayList<MaintenanceRecord> list = new CustomArrayList<>();
        for (MaintenanceRecord m : records) {
            if (m.vehicleReg.equals(reg)) list.add(m);
        }
        return list;
    }
}
