# Adom Logistics - Vehicle Tracking & Maintenance System (Console, Offline, Java)

An offline, console-based Fleet Management and Delivery System for Adom Logistics (Tema, Ghana).
Implements core data structures manually and persists to local text files.

Features

- Vehicle database (add/remove/search/list)
- Driver assignment (queue/stack) and activity tracking
- Delivery tracking (queue/linked list) with rerouting support
- Maintenance scheduler (min-heap) and maintenance records (nested map)
- Fuel efficiency reports and outlier flagging
- Sorting (insertion/merge/quick) and binary search on registration numbers
- File storage: data/vehicles.txt, data/drivers.txt, data/deliveries.txt, data/maintenance.txt

Data Structures (manual)

- CustomArrayList, CustomLinkedList, CustomQueue, CustomStack
- CustomHashMap (separate chaining)
- BinarySearchTree (BST) for mileage index
- MinHeap for maintenance scheduling
- Sorters (Insertion, Merge, Quick)
- BinarySearch on registration numbers

Requirements

- Java 17+ (no external libraries)

Project Layout

- java/src/com/adomlogistics/... (source)
- java/data/*.txt (data files)
- java/REPORT.md (algorithms and complexity analysis)

Build & Run

1) Compile (from java/):
   javac -d out $(find src -name "*.java")

2) Run:
   java -cp out com.adomlogistics.Main

3) Data files are read/written in java/data/*.txt

Notes

- On first run, empty data files are created if missing.
- Use the CLI menus to add data and run simulations.
- To reset, you can clear data files in java/data.
\`\`\`

```plaintext file="java/REPORT.md"
# REPORT — Algorithms, Data Structures, and Complexity

Overview
The system simulates decisions dispatchers make using manual data structures with offline file storage.

Core Entities
- Vehicle: registration, type, mileage, fuel usage (L/100km), driverId, lastServiceMileage, lastServiceDate
- Driver: id, name, experienceYears, homeBase, availability, recentDelays, infractions
- Delivery: packageId, origin, destination, assigned vehicle/driver, ETA, status
- MaintenanceRecord: vehicleReg, date, odometer, parts->{name:cost}, notes

Manual Data Structures
1) CustomArrayList<T> — dynamic array
   - Amortized O(1) append, O(n) insert/remove by index, O(1) get/set
   - Used by repositories and sorting inputs

2) CustomLinkedList<T> — singly linked list
   - O(1) addFirst, addLast; O(n) search; O(1) remove given node (if pointer known)
   - Used by queues and iteration where frequent enqueue/dequeue is needed

3) CustomQueue<T> — linked-list backed FIFO
   - O(1) enqueue/dequeue/peek
   - Used for available drivers and pending deliveries

4) CustomStack<T> — array-backed LIFO
   - O(1) push/pop/peek
   - Used to model recently returned drivers or undo-like flows (optional)

5) CustomHashMap<K,V> — separate chaining
   - Expected O(1) get/put/remove, O(n) worst-case
   - Used for entity lookups by IDs (regNo, driverId, packageId)

6) BinarySearchTree<T> — comparator-based BST
   - Average O(log n) insert/find; worst O(n) if unbalanced
   - Used to index vehicles by mileage; facilitates range queries/traversal by mileage

7) MinHeap<T> — comparator-based heap
   - O(log n) push/pop, O(1) peek
   - Used to prioritize vehicles due for maintenance (miles since last service or last service date)

8) Sorters — insertion/merge/quick
   - Insertion sort: O(n^2), small arrays, mostly-sorted inputs
   - Merge sort: O(n log n), stable; used for predictable ordering
   - Quick sort: Average O(n log n), in-place; worst O(n^2) mitigated by median-of-three pivot
   - We expose choice in the CLI; merge sort used by default for larger lists

9) BinarySearch — on sorted arrays/vectors
   - O(log n) search for registration numbers
   - Requires pre-sorted vehicle list by regNo

Algorithmic Decisions
- Driver Assignment: proximity-first (homeBase == origin), then highest experience; if none available in proximity, pick highest-experience overall. Implemented with queue of available drivers augmented by scan (O(n) on driver pool), acceptable at current scale.
- Rerouting Deliveries: reassign driver/vehicle if package status changes or route updates occur; we release previous driver to availability queue and enqueue a new assignment attempt.
- Maintenance Scheduler: min-heap on (currentMileage - lastServiceMileage). Pop flags the next vehicle due. We also record maintenance into a nested map (part->cost).
- Fuel Efficiency: compute average L/100km, standard deviation, flag outliers beyond 1.5σ (configurable). Sorting supports ranking by efficiency.

Persistence
- Plain CSV in data/*.txt. Loading is O(n). Save is O(n). Robust to missing files (created lazily). Simple escaping is avoided by forbidding commas in text fields in the CLI; multi-entries (parts) use '|' and ':'.

Complexity Summary
- Lookup by ID: CustomHashMap expected O(1)
- Add vehicle: O(1) into map + O(log n) into heap (if indexing maintenance) + O(log n) into BST (avg)
- Remove vehicle: O(1) map + O(n) heap remove (lazy rebuild or tagged removal) + O(log n) BST (avg)
- Assign driver: O(n) scan of availability (pool is small)
- Enqueue delivery: O(1) queue
- Schedule maintenance: O(log n) push/pop in heap
- Fuel report: O(n) stats + O(n log n) sorting

Modeling Decisions
- The dispatch logic and maintenance heuristics represent the domain decisions (proximity, experience, miles since service) in algorithms rather than hidden in frameworks.
- Using our own DS implementations makes trade-offs explicit and educational for in-house maintainers.

Limitations
- BST is not self-balancing (could degrade to O(n)). For production, an AVL/Red-Black tree is recommended (still manually implementable).
- Driver proximity is modeled via homeBase == origin; real geospatial distance can be integrated later.
\`\`\`

```plaintext file="java/data/vehicles.txt"
# regNo,type,mileage,fuelLPer100km,driverId,lastServiceMileage,lastServiceDate
# GT-1234-21,Truck,152340,28.4,DRV001,140000,2025-06-01


