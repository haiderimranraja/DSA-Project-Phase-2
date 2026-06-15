# Smart Parking Allocation & Vehicle Routing System

A Java (Swing) desktop application developed for the Data Structures and
Algorithms Semester Project (Phase 2). The system simulates a real-world
parking facility — vehicles enter through a single gate, are automatically
allocated the nearest available parking slot, can be searched, can exit
(freeing the slot for the next waiting vehicle), and can be guided to their
slot via the shortest route.

## Project Structure

```
SmartParkingSystem
├── src
│   ├── Main.java          -> Application entry point
│   ├── Node.java           -> Represents a point in the parking layout (entrance / intersection / slot)
│   ├── Graph.java          -> Adjacency list graph of the parking facility
│   ├── ParkingSlot.java     -> Represents a single parking slot
│   ├── Vehicle.java         -> Represents a vehicle
│   ├── Algorithm.java       -> BFS, DFS, Dijkstra, Merge Sort, Linear Search
│   ├── ParkingManager.java  -> Core business logic (registration, exit, search, routing, reports)
│   └── ParkingGUI.java       -> Java Swing graphical interface
└── README.md
```

## Data Structures Used

| Data Structure         | Where it is used                                                   |
|-------------------------|--------------------------------------------------------------------|
| Graph (Adjacency List)  | `Graph.java` – models the parking facility layout (entrance, intersections, slots, roads) |
| HashMap                 | `ParkingManager.java` – `vehicleRecords` for O(1) vehicle lookup, and `slots` for slot lookup |
| ArrayList               | Used throughout for dynamic lists (slots, vehicles, paths, reports) |
| Queue (FIFO)            | `waitingQueue` – vehicles waiting when the parking is full          |
| Stack                   | `activityLog` – stores recent operations (entry/exit/queue events)  |
| Set                     | Used internally by BFS/DFS to track visited nodes                  |

## Algorithms Implemented

| Algorithm        | Purpose                                                                 |
|-------------------|--------------------------------------------------------------------------|
| Breadth-First Search (BFS) | Finds the **nearest vacant parking slot** from the entrance, level by level |
| Depth-First Search (DFS)   | Verifies that all parking zones in the layout are reachable/connected |
| Dijkstra's Algorithm        | Calculates the **shortest route** (by distance) from the entrance to an allocated slot |
| Linear Search              | Demonstrates a linear scan to find a vehicle by registration number |
| Merge Sort                 | Sorts parking slots by usage count for the occupancy report |

## How to Run

1. Install Java JDK (Java 17 or later recommended; tested with Java 21).
2. Open the project folder in any IDE (IntelliJ IDEA / Eclipse / VS Code) **or** use the command line:

```bash
cd SmartParkingSystem/src
javac *.java
java Main
```

3. The application window will open with the following tabs:
   - **Parking Map** – live visual map of the facility (graph)
   - **Vehicle Entry** – register a new vehicle (auto-allocates nearest slot via BFS)
   - **Vehicle Exit** – process a vehicle exit (frees slot, serves waiting queue)
   - **Search Vehicle** – search by registration number (HashMap vs Linear Search)
   - **Route Finder** – shortest route to a slot (Dijkstra) + connectivity check (DFS)
   - **Waiting Queue** – live view of the FIFO waiting queue
   - **Reports** – occupancy report sorted by usage (Merge Sort)
   - **Activity History** – recent operations (Stack, most recent first)

## Sample Usage

1. Go to **Vehicle Entry** and register a few vehicles (e.g., `ABC-123`, owner `Ali`, type `Car`).
2. Watch the **Parking Map** tab — the nearest vacant slot turns red (occupied).
3. Go to **Route Finder**, select the allocated slot, and click **Find Shortest Route (Dijkstra)**
   to see the path highlighted in red on the map.
4. Register more vehicles than there are free normal slots to see the **Waiting Queue** fill up.
5. Go to **Vehicle Exit**, exit a parked vehicle — the next waiting vehicle is automatically allocated.
6. Check **Reports** to see slots sorted by how many times they have been used.
7. Check **Activity History** to see a stack-based log of everything that happened.

## Author

Haider Imran Raja | L1F24BSSE0372 | Section SED-7
