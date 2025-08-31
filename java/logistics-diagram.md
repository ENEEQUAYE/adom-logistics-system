# Logistics System Class Diagram

```mermaid
classDiagram
    direction TB

    %% Domain Models
    class Vehicle {
        +String regNo
        +String type
        +long mileage
        +double fuelLPer100km
        +String driverId
        +long lastServiceMileage
        +LocalDate lastServiceDate
    }

    class Driver {
        +String id
        +String name
        +int experienceYears
        +boolean available
        +String homeBase
        +int recentDelays
        +int infractions
    }

    class Delivery {
        +String packageId
        +String origin
        +String destination
        +String vehicleReg
        +String driverId
        +LocalDateTime eta
        +String status
        +String routeNote
    }

    class MaintenanceRecord {
        +String vehicleReg
        +LocalDate date
        +long odometer
        +CustomHashMap partsCosts
        +String notes
    }

    %% Data Structures
    class CustomArrayList~T~
    class CustomLinkedList~T~
    class CustomQueue~T~
    class CustomStack~T~
    class CustomHashMap~K,V~
    class BinarySearchTree~T~
    class MinHeap~T~

    CustomQueue~T~ *-- CustomLinkedList~T~
    CustomStack~T~ *-- CustomArrayList~T~
    MinHeap~T~ *-- CustomArrayList~T~

    %% Utilities
    class Sorters
    class BinarySearch

    %% Repositories
    class VehicleRepository {
        +add(Vehicle v) boolean
        +remove(String reg) Vehicle
        +getByReg(String reg) Vehicle
        +allVehicles() CustomArrayList~Vehicle~
        +nextDueMaintenance() Vehicle
        +updateService(String reg, long odo, LocalDate date) void
    }

    class DriverRepository {
        +add(Driver d) void
        +get(String id) Driver
        +setAvailability(String id, boolean avail) void
        +pollAvailable() Driver
        +allDrivers() CustomArrayList~Driver~
    }

    class DeliveryRepository {
        +enqueue(Delivery d) void
        +dequeue() Delivery
        +get(String id) Delivery
        +allDeliveries() CustomArrayList~Delivery~
    }

    class MaintenanceRepository {
        +add(MaintenanceRecord m) void
        +all() CustomArrayList~MaintenanceRecord~
        +forVehicle(String reg) CustomArrayList~MaintenanceRecord~
    }

    VehicleRepository ..> CustomHashMap~String,Vehicle~
    VehicleRepository ..> BinarySearchTree~Vehicle~
    VehicleRepository ..> MinHeap~Vehicle~
    DriverRepository ..> CustomHashMap~String,Driver~
    DriverRepository ..> CustomQueue~Driver~
    DeliveryRepository ..> CustomHashMap~String,Delivery~
    DeliveryRepository ..> CustomQueue~Delivery~
    MaintenanceRepository ..> CustomArrayList~MaintenanceRecord~

    %% Services
    class DispatcherService {
        +pickDriverFor(Delivery d) Driver
        +pickVehicleFor(String type) Vehicle
    }

    class MaintenanceService {
        +recordService(String reg, long odometer, String[] partNames, double[] partCosts, String notes) void
    }

    class FuelStats {
        +double mean
        +double stddev
        +double upperBound
    }

    class ReportService {
        +computeFuelStats() FuelStats
        +sortedByFuelAscending(String algorithm) CustomArrayList~Vehicle~
        +sortedByMileage(String algorithm) CustomArrayList~Vehicle~
    }

    class SearchService {
        +binarySearchByReg(String regNo) Vehicle
    }

    DispatcherService ..> DriverRepository
    DispatcherService ..> VehicleRepository
    MaintenanceService ..> VehicleRepository
    MaintenanceService ..> MaintenanceRepository
    ReportService ..> VehicleRepository
    ReportService ..> Sorters
    SearchService ..> VehicleRepository
    SearchService ..> BinarySearch
    SearchService ..> Sorters

    %% Persistence
    class FileStorage {
        +ensureFiles() void
        +loadVehicles() CustomArrayList~Vehicle~
        +saveVehicles(Iterable~Vehicle~ vs) void
        +loadDrivers() CustomArrayList~Driver~
        +saveDrivers(Iterable~Driver~ ds) void
        +loadDeliveries() CustomArrayList~Delivery~
        +saveDeliveries(Iterable~Delivery~ ds) void
        +loadMaintenance() CustomArrayList~MaintenanceRecord~
        +saveMaintenance(Iterable~MaintenanceRecord~ ms) void
    }

    FileStorage ..> Vehicle
    FileStorage ..> Driver
    FileStorage ..> Delivery
    FileStorage ..> MaintenanceRecord

    %% App
    class Main

    Main ..> FileStorage
    Main ..> VehicleRepository
    Main ..> DriverRepository
    Main ..> DeliveryRepository
    Main ..> MaintenanceRepository
    Main ..> DispatcherService
    Main ..> MaintenanceService
    Main ..> ReportService
    Main ..> SearchService
```
