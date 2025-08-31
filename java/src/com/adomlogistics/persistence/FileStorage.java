package com.adomlogistics.persistence;

import com.adomlogistics.ds.CustomArrayList;
import com.adomlogistics.ds.CustomHashMap;
import com.adomlogistics.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FileStorage {
  private final File vehiclesFile;
  private final File driversFile;
  private final File deliveriesFile;
  private final File maintenanceFile;

  public FileStorage(File dataDir) {
      File plural = new File(dataDir, "vehicles.txt");
      File singular = new File(dataDir, "vehicle.txt");
      // Backward compatibility: if a legacy "vehicle.txt" exists and "vehicles.txt" does not, use it for reading/writing.
      this.vehiclesFile = (singular.exists() && !plural.exists()) ? singular : plural;
      this.driversFile = new File(dataDir, "drivers.txt");
      this.deliveriesFile = new File(dataDir, "deliveries.txt");
      this.maintenanceFile = new File(dataDir, "maintenance.txt");
  }

  public void ensureFiles() throws IOException {
      File[] files = {vehiclesFile, driversFile, deliveriesFile, maintenanceFile};
      for (File f : files) {
          if (!f.getParentFile().exists()) f.getParentFile().mkdirs();
          if (!f.exists()) {
              try (FileOutputStream fos = new FileOutputStream(f, true)) {
                  // create empty
              }
          }
      }
  }

  public CustomArrayList<Vehicle> loadVehicles() throws IOException {
      CustomArrayList<Vehicle> list = new CustomArrayList<>();
      try (BufferedReader br = reader(vehiclesFile)) {
          String line;
          while ((line = br.readLine()) != null) {
              line = stripComments(line);
              if (line.isEmpty()) continue;
              String[] parts = line.split(",", -1);
              if (parts.length < 7) continue;
              Vehicle v = new Vehicle(
                      parts[0].trim(),
                      parts[1].trim(),
                      Long.parseLong(parts[2].trim()),
                      Double.parseDouble(parts[3].trim()),
                      emptyToNull(parts[4].trim()),
                      Long.parseLong(parts[5].trim()),
                      LocalDate.parse(parts[6].trim())
              );
              list.add(v);
          }
      }
      return list;
  }

  public void saveVehicles(Iterable<Vehicle> vehicles) throws IOException {
      try (PrintWriter pw = writer(vehiclesFile)) {
          pw.println("# regNo,type,mileage,fuelLPer100km,driverId,lastServiceMileage,lastServiceDate");
          for (Vehicle v : vehicles) {
              pw.printf("%s,%s,%d,%.4f,%s,%d,%s%n",
                      sanitize(v.regNo), sanitize(v.type), v.mileage, v.fuelLPer100km,
                      sanitize(v.driverId), v.lastServiceMileage, v.lastServiceDate);
          }
      }
  }

  public CustomArrayList<Driver> loadDrivers() throws IOException {
      CustomArrayList<Driver> list = new CustomArrayList<>();
      try (BufferedReader br = reader(driversFile)) {
          String line;
          while ((line = br.readLine()) != null) {
              line = stripComments(line);
              if (line.isEmpty()) continue;
              String[] p = line.split(",", -1);
              if (p.length < 7) continue;
              Driver d = new Driver(
                      p[0].trim(),
                      p[1].trim(),
                      Integer.parseInt(p[2].trim()),
                      Boolean.parseBoolean(p[3].trim()),
                      p[4].trim(),
                      Integer.parseInt(p[5].trim()),
                      Integer.parseInt(p[6].trim())
              );
              list.add(d);
          }
      }
      return list;
  }

  public void saveDrivers(Iterable<Driver> drivers) throws IOException {
      try (PrintWriter pw = writer(driversFile)) {
          pw.println("# id,name,experienceYears,available,homeBase,recentDelays,infractions");
          for (Driver d : drivers) {
              pw.printf("%s,%s,%d,%s,%s,%d,%d%n",
                      sanitize(d.id), sanitize(d.name), d.experienceYears, d.available,
                      sanitize(d.homeBase), d.recentDelays, d.infractions);
          }
      }
  }

  public CustomArrayList<Delivery> loadDeliveries() throws IOException {
      CustomArrayList<Delivery> list = new CustomArrayList<>();
      try (BufferedReader br = reader(deliveriesFile)) {
          String line;
          while ((line = br.readLine()) != null) {
              line = stripComments(line);
              if (line.isEmpty()) continue;
              String[] p = line.split(",", -1);
              if (p.length < 8) continue;
              Delivery d = new Delivery(
                      p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                      p[4].trim(),
                      LocalDateTime.parse(p[5].trim()),
                      p[6].trim(),
                      p[7].trim()
              );
              list.add(d);
          }
      }
      return list;
  }

  public void saveDeliveries(Iterable<Delivery> deliveries) throws IOException {
      try (PrintWriter pw = writer(deliveriesFile)) {
          pw.println("# packageId,origin,destination,vehicleReg,driverId,etaIso,status,routeNote");
          for (Delivery d : deliveries) {
              pw.printf("%s,%s,%s,%s,%s,%s,%s,%s%n",
                      sanitize(d.packageId), sanitize(d.origin), sanitize(d.destination),
                      sanitize(d.vehicleReg), sanitize(d.driverId),
                      d.eta, sanitize(d.status), sanitize(d.routeNote));
          }
      }
  }

  public CustomArrayList<MaintenanceRecord> loadMaintenance() throws IOException {
      CustomArrayList<MaintenanceRecord> list = new CustomArrayList<>();
      try (BufferedReader br = reader(maintenanceFile)) {
          String line;
          while ((line = br.readLine()) != null) {
              line = stripComments(line);
              if (line.isEmpty()) continue;
              String[] p = line.split(",", -1);
              if (p.length < 5) continue;
              MaintenanceRecord mr = new MaintenanceRecord(
                      p[0].trim(),
                      LocalDate.parse(p[1].trim()),
                      Long.parseLong(p[2].trim()),
                      p[4].trim()
              );
              String parts = p[3].trim();
              if (!parts.isEmpty()) {
                  String[] kvs = parts.split("\\|");
                  for (String kv : kvs) {
                      String[] s = kv.split(":");
                      if (s.length == 2) {
                          mr.partsCosts.put(s[0], Double.parseDouble(s[1]));
                      }
                  }
              }
              list.add(mr);
          }
      }
      return list;
  }

  public void saveMaintenance(Iterable<MaintenanceRecord> recs) throws IOException {
      try (PrintWriter pw = writer(maintenanceFile)) {
          pw.println("# vehicleReg,dateIso,odometer,parts(pipe-separated part:cost),notes");
          for (MaintenanceRecord m : recs) {
              StringBuilder parts = new StringBuilder();
              m.partsCosts.forEach((k, v) -> parts.append(k).append(":").append(v).append("|"));
              if (parts.length() > 0) parts.setLength(parts.length()-1);
              pw.printf("%s,%s,%d,%s,%s%n",
                      sanitize(m.vehicleReg), m.date, m.odometer, parts, sanitize(m.notes));
          }
      }
  }

  private BufferedReader reader(File f) throws FileNotFoundException {
      return new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
  }
  private PrintWriter writer(File f) throws FileNotFoundException {
      return new PrintWriter(new OutputStreamWriter(new FileOutputStream(f, false), StandardCharsets.UTF_8), true);
  }

  private static String stripComments(String line) {
      if (line == null) return "";
      line = line.trim();
      if (line.isEmpty() || line.startsWith("#")) return "";
      return line;
  }

  private static String sanitize(String s) {
      if (s == null) return "";
      // forbid commas/newlines in CSV cells
      return s.replace(",", " ").replace("\n", " ").replace("\r", " ");
  }
  private static String emptyToNull(String s) { return s.isEmpty() ? null : s; }
}
