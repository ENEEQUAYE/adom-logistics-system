package com.adomlogistics;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.model.Delivery;
import com.adomlogistics.model.Driver;
import com.adomlogistics.model.MaintenanceRecord;
import com.adomlogistics.model.Vehicle;
import com.adomlogistics.persistence.FileStorage;
import com.adomlogistics.repo.DeliveryRepository;
import com.adomlogistics.repo.DriverRepository;
import com.adomlogistics.repo.MaintenanceRepository;
import com.adomlogistics.repo.VehicleRepository;
import com.adomlogistics.service.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Scanner;

public class Main {
private final VehicleRepository vehicleRepo = new VehicleRepository();
private final DriverRepository driverRepo = new DriverRepository();
private final DeliveryRepository deliveryRepo = new DeliveryRepository();
private final MaintenanceRepository maintRepo = new MaintenanceRepository();
private FileStorage storage;

private DispatcherService dispatcher;
private MaintenanceService maintenance;
private ReportService reports;
private SearchService search;

// --- Table printing helpers ---
private void printVehicleTable(CustomArrayList<Vehicle> vehicles) {
    System.out.printf("%-10s %-10s %-10s %-10s %-10s %-15s %-12s\n", "RegNo", "Type", "Mileage", "Fuel(L/100km)", "DriverID", "LastService", "LastServiceMi");
    for (Vehicle v : vehicles) {
        System.out.printf("%-10s %-10s %-10d %-14.2f %-10s %-15s %-12d\n",
                v.regNo, v.type, v.mileage, v.fuelLPer100km, v.driverId == null ? "-" : v.driverId,
                v.lastServiceDate, v.lastServiceMileage);
    }
}

private void printDriverTable(CustomArrayList<Driver> drivers) {
    System.out.printf("%-8s %-18s %-6s %-10s %-8s %-10s %-10s\n", "ID", "Name", "Exp", "Available", "Base", "Delays", "Infractions");
    for (Driver d : drivers) {
        System.out.printf("%-8s %-18s %-6d %-10s %-8s %-10d %-10d\n",
                d.id, d.name, d.experienceYears, d.available, d.homeBase, d.recentDelays, d.infractions);
    }
}

private void printDeliveryTable(CustomArrayList<Delivery> deliveries) {
    System.out.printf("%-10s %-12s %-12s %-10s %-8s %-20s %-12s %-10s\n", "PkgID", "Origin", "Dest", "Vehicle", "Driver", "ETA", "Status", "Note");
    for (Delivery d : deliveries) {
        System.out.printf("%-10s %-12s %-12s %-10s %-8s %-20s %-12s %-10s\n",
                d.packageId, d.origin, d.destination, d.vehicleReg == null ? "-" : d.vehicleReg,
                d.driverId == null ? "-" : d.driverId, d.eta, d.status, d.routeNote == null ? "" : d.routeNote);
    }
}

private void printMaintenanceTable(CustomArrayList<MaintenanceRecord> records) {
    System.out.printf("%-10s %-10s %-30s %-10s %-20s\n", "RegNo", "Odometer", "Parts:Cost", "Date", "Notes");
    for (MaintenanceRecord m : records) {
        StringBuilder partsCosts = new StringBuilder();
        m.partsCosts.forEach((part, cost) -> partsCosts.append(part).append(":").append(String.format("%.2f", cost)).append(", "));
        String partsCostsStr = partsCosts.length() > 0 ? partsCosts.substring(0, partsCosts.length()-2) : "";
        System.out.printf("%-10s %-10d %-30s %-10s %-20s\n",
                m.vehicleReg, m.odometer, partsCostsStr, m.date, m.notes == null ? "" : m.notes);
    }
}

public static void main(String[] args) {
    new Main().run();
}

private void run() {
    try {
        File dataDir = new File("java/data");
        storage = new FileStorage(dataDir);
        storage.ensureFiles();
        loadAll();

        dispatcher = new DispatcherService(driverRepo, vehicleRepo);
        maintenance = new MaintenanceService(vehicleRepo, maintRepo);
        reports = new ReportService(vehicleRepo);
        search = new SearchService(vehicleRepo);

        loop();
        saveAll();
        System.out.println("Goodbye.");
    } catch (Exception e) {
        System.err.println("Fatal: " + e.getMessage());
        e.printStackTrace();
    }
}

private void loadAll() throws IOException {
    CustomArrayList<Vehicle> vehicles = storage.loadVehicles();
    for (Vehicle v : vehicles) vehicleRepo.indexVehicle(v);

    CustomArrayList<Driver> drivers = storage.loadDrivers();
    for (Driver d : drivers) driverRepo.add(d);

    CustomArrayList<Delivery> dels = storage.loadDeliveries();
    for (Delivery d : dels) deliveryRepo.enqueue(d);

    CustomArrayList<MaintenanceRecord> mrs = storage.loadMaintenance();
    for (MaintenanceRecord m : mrs) maintRepo.add(m);
}

private void saveAll() throws IOException {
    storage.saveVehicles(vehicleRepo.allVehicles());
    storage.saveDrivers(driverRepo.allDrivers());
    storage.saveDeliveries(deliveryRepo.allDeliveries());
    storage.saveMaintenance(maintRepo.all());
}

private void saveQuietly() {
    try {
        saveAll();
        System.out.println("Auto-saved.");
    } catch (IOException e) {
        System.err.println("Auto-save failed: " + e.getMessage());
    }
}

private void loop() throws IOException {
    Scanner sc = new Scanner(System.in);
    while (true) {
        System.out.println("\n=== Adom Logistics Fleet System ===");
        System.out.println("1) Vehicles");
        System.out.println("2) Drivers");
        System.out.println("3) Deliveries");
        System.out.println("4) Maintenance");
        System.out.println("5) Reports & Search");
        System.out.println("6) Save");
        System.out.println("0) Exit");
        System.out.print("> ");
        String choice = sc.nextLine().trim();
        switch (choice) {
            case "1": vehiclesMenu(sc); break;
            case "2": driversMenu(sc); break;
            case "3": deliveriesMenu(sc); break;
            case "4": maintenanceMenu(sc); break;
            case "5": reportsMenu(sc); break;
            case "6": saveAll(); System.out.println("Saved."); break;
            case "0": return;
            default: System.out.println("Invalid choice.");
        }
    }
}

private void vehiclesMenu(Scanner sc) {
    while (true) {
        System.out.println("\n--- Vehicles ---");
        System.out.println("1) Add vehicle");
        System.out.println("2) Remove vehicle");
        System.out.println("3) List vehicles");
        System.out.println("4) Search vehicle by reg (binary search)");
        System.out.println("0) Back");
        System.out.print("> ");
        String c = sc.nextLine().trim();
        if ("0".equals(c)) return;
        try {
            switch (c) {
                case "1":
                    System.out.print("RegNo: "); String reg = sc.nextLine().trim();
                    System.out.print("Type (Truck/Van/...): "); String type = sc.nextLine().trim();
                    System.out.print("Mileage: "); String milStr = sc.nextLine().trim();
                    if (!milStr.matches("\\d+")) {
                        System.out.println("Error: Mileage must be a number.");
                        break;
                    }
                    long mil = Long.parseLong(milStr);
                    System.out.print("Fuel (L/100km): "); String fuelStr = sc.nextLine().trim();
                    if (!fuelStr.matches("\\d+(\\.\\d+)?")) {
                        System.out.println("Error: Fuel must be a number.");
                        break;
                    }
                    double fuel = Double.parseDouble(fuelStr);
                    Vehicle v = new Vehicle(reg, type, mil, fuel, null, mil, LocalDate.now());
                    if (vehicleRepo.add(v)) {
                        System.out.println("Added.");
                        saveQuietly();
                    } else {
                        System.out.println("Vehicle already exists.");
                    }
                    break;
                case "2":
                    System.out.print("RegNo to remove: "); String reg2 = sc.nextLine().trim();
                    Vehicle rm = vehicleRepo.remove(reg2);
                    if (rm != null) {
                        System.out.println("Removed.");
                        saveQuietly();
                    } else {
                        System.out.println("Not found.");
                    }
                    break;
                case "3":
                    CustomArrayList<Vehicle> vs = vehicleRepo.allVehicles();
                    // Default merge sort by mileage
                    vs = new ReportService(vehicleRepo).sortedByMileage("merge");
                    printVehicleTable(vs);
                    break;
                case "4":
                    System.out.print("RegNo: "); String r = sc.nextLine().trim();
                    Vehicle sv = search.binarySearchByReg(r);
                    System.out.println(sv != null ? sv : "Not found.");
                    break;
                default:
                    System.out.println("Invalid.");
            }
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}

private void driversMenu(Scanner sc) {
    while (true) {
        System.out.println("\n--- Drivers ---");
        System.out.println("1) Add driver");
        System.out.println("2) List drivers (sort by name)");
        System.out.println("3) Toggle availability");
        System.out.println("4) Record delay/infraction");
        System.out.println("0) Back");
        System.out.print("> ");
        String c = sc.nextLine().trim();
        if ("0".equals(c)) return;
        try {
            switch (c) {
                case "1":
                    System.out.print("ID: "); String id = sc.nextLine().trim();
                    System.out.print("Name: "); String name = sc.nextLine().trim();
                    if (!name.matches("[a-zA-Z ]+")) {
                        System.out.println("Error: Name must contain only letters and spaces.");
                        break;
                    }
                    System.out.print("Experience years: "); String expStr = sc.nextLine().trim();
                    if (!expStr.matches("\\d+")) {
                        System.out.println("Error: Experience years must be a number.");
                        break;
                    }
                    int exp = Integer.parseInt(expStr);
                    System.out.print("Home base (city): "); String base = sc.nextLine().trim();
                    Driver d = new Driver(id, name, exp, true, base, 0, 0);
                    driverRepo.add(d);
                    System.out.println("Added and set available.");
                    saveQuietly();
                    break;
                case "2":
                    CustomArrayList<Driver> ds = driverRepo.allDrivers();
                    // insertion sort for small lists by name
                    com.adomlogistics.util.Sorters.insertionSort(ds, Comparator.comparing(dr -> dr.name.toLowerCase()));
                    printDriverTable(ds);
                    break;
                case "3":
                    System.out.print("Driver ID: "); String id2 = sc.nextLine().trim();
                    System.out.print("Set available? (true/false): "); boolean av = Boolean.parseBoolean(sc.nextLine().trim());
                    driverRepo.setAvailability(id2, av);
                    System.out.println("Updated.");
                    saveQuietly();
                    break;
                case "4":
                    System.out.print("Driver ID: "); String id3 = sc.nextLine().trim();
                    Driver drvRec = driverRepo.get(id3);
                    if (drvRec == null) { System.out.println("Driver not found."); break; }
                    System.out.print("Record (delay/infraction): "); String recType = sc.nextLine().trim().toLowerCase();
                    if ("delay".equals(recType)) {
                        drvRec.recentDelays++;
                        System.out.println("Recorded delay. Total delays: " + drvRec.recentDelays);
                        saveQuietly();
                    } else if ("infraction".equals(recType)) {
                        drvRec.infractions++;
                        System.out.println("Recorded infraction. Total infractions: " + drvRec.infractions);
                        saveQuietly();
                    } else {
                        System.out.println("Unknown type. Use 'delay' or 'infraction'.");
                    }
                    break;
                default:
                    System.out.println("Invalid.");
            }
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}

private void deliveriesMenu(Scanner sc) {
    while (true) {
        System.out.println("\n--- Deliveries ---");
        System.out.println("1) Create & assign delivery");
        System.out.println("2) Process next queued delivery");
        System.out.println("3) Update delivery (status/route)");
        System.out.println("4) List deliveries");
        System.out.println("0) Back");
        System.out.print("> ");
        String c = sc.nextLine().trim();
        if ("0".equals(c)) return;
        try {
            switch (c) {
                case "1":
                    System.out.print("Package ID: "); String pid = sc.nextLine().trim();
                    System.out.print("Origin: "); String origin = sc.nextLine().trim();
                    System.out.print("Destination: "); String dest = sc.nextLine().trim();
                    System.out.print("Vehicle type preferred (leave blank for any): "); String vtype = sc.nextLine().trim();

                    Driver dr = dispatcher.pickDriverFor(new Delivery(pid, origin, dest, null, null, LocalDateTime.now().plusHours(4), "Pending", "New"));
                    if (dr == null) { System.out.println("No available driver."); break; }
                    Vehicle vv = dispatcher.pickVehicleFor(vtype);
                    if (vv == null) { System.out.println("No vehicle available."); break; }

                    vv.driverId = dr.id;

                    Delivery del = new Delivery(pid, origin, dest, vv.regNo, dr.id, LocalDateTime.now().plusHours(6), "Pending", "Assigned");
                    deliveryRepo.enqueue(del);
                    System.out.println("Delivery queued: " + del);
                    saveQuietly();
                    break;
                case "2":
                    Delivery next = deliveryRepo.dequeue();
                    if (next == null) { System.out.println("Queue empty."); break; }
                    next.status = "InTransit";
                    System.out.println("Started: " + next);
                    // simulate completion
                    next.status = "Delivered";
                    System.out.println("Completed: " + next);
                    // release driver
                    Driver done = driverRepo.get(next.driverId);
                    if (done != null) driverRepo.setAvailability(done.id, true);
                    // update vehicle mileage (+ arbitrary)
                    Vehicle v = vehicleRepo.getByReg(next.vehicleReg);
                    if (v != null) v.mileage += 250; // simple simulation
                    saveQuietly();
                    break;
                case "3":
                    System.out.print("Package ID: "); String pid2 = sc.nextLine().trim();
                    Delivery upd = deliveryRepo.get(pid2);
                    if (upd == null) { System.out.println("Not found."); break; }
                    System.out.print("New status (Pending/InTransit/Delivered/Delayed/Rerouted): "); String st = sc.nextLine().trim();
                    System.out.print("Route note: "); String note = sc.nextLine().trim();
                    upd.status = st; upd.routeNote = note;
                    // driver activity updates based on status
                    if ("Delayed".equalsIgnoreCase(st)) {
                        Driver drUpd = driverRepo.get(upd.driverId);
                        if (drUpd != null) {
                            drUpd.recentDelays++;
                            System.out.println("Driver " + drUpd.id + " delay count incremented to " + drUpd.recentDelays);
                        }
                    }
                    if ("Delivered".equalsIgnoreCase(st)) {
                        // releasing driver if marking delivered via this update flow
                        Driver drUpd = driverRepo.get(upd.driverId);
                        if (drUpd != null) {
                            driverRepo.setAvailability(drUpd.id, true);
                            System.out.println("Driver " + drUpd.id + " is now available.");
                        }
                    }
                    if ("Rerouted".equalsIgnoreCase(st)) {
                        // reassign
                        Driver newD = dispatcher.pickDriverFor(upd);
                        if (newD != null) {
                            // release old
                            Driver old = driverRepo.get(upd.driverId);
                            if (old != null) driverRepo.setAvailability(old.id, true);
                            upd.driverId = newD.id;
                            System.out.println("Reassigned driver: " + newD.id);
                        } else {
                            System.out.println("No driver available for reroute.");
                        }
                    }
                    System.out.println("Updated: " + upd);
                    saveQuietly();
                    break;
                case "4":
                    CustomArrayList<Delivery> dels = deliveryRepo.allDeliveries();
                    printDeliveryTable(dels);
                    break;
                default:
                    System.out.println("Invalid.");
            }
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}

private void maintenanceMenu(Scanner sc) {
    while (true) {
        System.out.println("\n--- Maintenance ---");
        System.out.println("1) Next due (by mileage since last service)");
        System.out.println("2) Record maintenance");
        System.out.println("3) List maintenance records (by vehicle)");
        System.out.println("0) Back");
        System.out.print("> ");
        String c = sc.nextLine().trim();
        if ("0".equals(c)) return;
        try {
            switch (c) {
                case "1":
                    Vehicle due = vehicleRepo.nextDueMaintenance();
                    if (due == null) System.out.println("No vehicles.");
                    else System.out.println("Due: " + due + " (+" + (due.mileage - due.lastServiceMileage) + " km)");
                    break;
                case "2":
                    System.out.print("Vehicle reg: "); String reg = sc.nextLine().trim();
                    Vehicle v = vehicleRepo.getByReg(reg);
                    if (v == null) { System.out.println("Not found."); break; }
                    System.out.print("Odometer now: "); String odoStr = sc.nextLine().trim();
                    if (!odoStr.matches("\\d+")) {
                        System.out.println("Error: Odometer must be a number.");
                        break;
                    }
                    long odo = Long.parseLong(odoStr);
                    System.out.print("Number of parts: "); String nStr = sc.nextLine().trim();
                    if (!nStr.matches("\\d+")) {
                        System.out.println("Error: Number of parts must be a number.");
                        break;
                    }
                    int n = Integer.parseInt(nStr);
                    String[] parts = new String[n];
                    double[] costs = new double[n];
                    for (int i = 0; i < n; i++) {
                        System.out.print("Part name #" + (i+1) + ": "); parts[i] = sc.nextLine().trim();
                        System.out.print("Part cost #" + (i+1) + ": ");
                        String costStr = sc.nextLine().trim();
                        if (!costStr.matches("\\d+(\\.\\d+)?")) {
                            System.out.println("Error: Part cost must be a number.");
                            i--; // retry this part
                            continue;
                        }
                        costs[i] = Double.parseDouble(costStr);
                    }
                    System.out.print("Notes: "); String notes = sc.nextLine().trim();
                    maintenance.recordService(reg, odo, parts, costs, notes);
                    System.out.println("Recorded.");
                    saveQuietly();
                    break;
                case "3":
                    System.out.print("Vehicle reg: "); String vr = sc.nextLine().trim();
                    CustomArrayList<MaintenanceRecord> list = maintRepo.forVehicle(vr);
                    printMaintenanceTable(list);
                    break;
                default:
                    System.out.println("Invalid.");
            }
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}

private void reportsMenu(Scanner sc) {
    while (true) {
        System.out.println("\n--- Reports & Search ---");
        System.out.println("1) Fuel efficiency (sorted + outliers)");
        System.out.println("2) Vehicles sorted by mileage (choose algorithm)");
        System.out.println("3) Binary search by RegNo");
        System.out.println("0) Back");
        System.out.print("> ");
        String c = sc.nextLine().trim();
        if ("0".equals(c)) return;
        try {
            switch (c) {
                case "1":
                    ReportService.FuelStats fs = reports.computeFuelStats();
                    System.out.printf("Avg: %.2f L/100km, StdDev: %.2f, Outlier> %.2f%n", fs.mean, fs.stddev, fs.upperBound);
                    CustomArrayList<Vehicle> sorted = reports.sortedByFuelAscending("merge");
                    printVehicleTable(sorted);
                    for (Vehicle v : sorted) {
                        if (v.fuelLPer100km > fs.upperBound) {
                            System.out.println("OUTLIER: " + v.regNo);
                        }
                    }
                    break;
                case "2":
                    System.out.print("Algorithm (insertion/merge/quick): ");
                    String algo = sc.nextLine().trim().toLowerCase();
                    CustomArrayList<Vehicle> ml = reports.sortedByMileage(algo);
                    printVehicleTable(ml);
                    break;
                case "3":
                    System.out.print("RegNo: "); String r = sc.nextLine().trim();
                    Vehicle sv = search.binarySearchByReg(r);
                    System.out.println(sv != null ? sv : "Not found.");
                    break;
                default:
                    System.out.println("Invalid.");
            }
        } catch (Exception ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}
}
