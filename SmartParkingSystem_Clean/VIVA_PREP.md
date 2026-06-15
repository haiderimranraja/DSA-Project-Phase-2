# Viva Preparation – Smart Parking Allocation & Vehicle Routing System

Quick talking points. Be ready to open each file and point at the relevant
code while explaining.

## 1. Project in one line
"My system simulates a parking facility as a graph. When a vehicle arrives,
BFS finds the nearest free slot. If full, the vehicle joins a FIFO queue.
Dijkstra gives the shortest route from the gate to the allocated slot."

## 2. Data Structures – where & why

- **Graph (Adjacency List) – `Graph.java`**
  Nodes = Entrance, Intersections (A, B, C), Parking Slots (S1–S10).
  Edges = roads with distances (weights). Adjacency list = `HashMap<String, List<Edge>>`
  → chosen because it's memory-efficient for sparse graphs (most nodes connect
  to only 2–4 others).

- **HashMap – `ParkingManager.java`**
  `vehicleRecords` maps registration number → Vehicle object → O(1) lookup
  during search and exit, instead of scanning a list.

- **ArrayList**
  Used for dynamic collections: list of slots for reports, list of vehicles,
  path returned by Dijkstra/DFS.

- **Queue (FIFO) – `waitingQueue`**
  When parking is full, vehicles wait in arrival order. First vehicle in
  is the first one allocated a slot when one frees up — fairness.

- **Stack – `activityLog`**
  Every entry/exit/queue event is pushed onto a stack so the most recent
  activity always appears first (LIFO) — like an "undo history".

- **Set**
  Used inside BFS and DFS (`visited` set) to avoid revisiting nodes and
  prevent infinite loops in the graph.

## 3. Algorithms – why each one was chosen

- **BFS (`bfsNearestVacantSlot`)**
  Explores the graph level-by-level from the entrance, so the *first*
  vacant slot it finds is guaranteed to be the *nearest* one (fewest road
  hops). Used every time a vehicle enters or the queue is processed.

- **DFS (`dfsTraversal`)**
  Recursively explores as deep as possible before backtracking. Used to
  verify that every parking zone is reachable from the entrance (layout
  connectivity check) — important for validating the facility design.

- **Dijkstra's Algorithm (`dijkstraShortestPath`)**
  Once a slot is allocated, the driver needs the *shortest distance*
  route (not just fewest hops, but lowest total road distance), so
  Dijkstra is used with a priority queue.

- **Linear Search (`linearSearchVehicle`)**
  Included to demonstrate the contrast with HashMap: scans the vehicle
  list one by one — O(n) — vs HashMap's O(1) average lookup.

- **Merge Sort (`mergeSort`)**
  Sorts parking slots by usage count for the report tab. Chosen as a
  classic O(n log n) divide-and-conquer algorithm (instead of
  `Collections.sort`) to demonstrate manual implementation.

## 4. Likely Questions & Short Answers

**Q: Why BFS and not DFS for nearest slot allocation?**
A: BFS explores nodes in order of distance (hops) from the source, so the
first matching node found is guaranteed nearest. DFS could find a far slot
first by going deep down one branch.

**Q: What happens if the parking lot is full?**
A: The vehicle is added to the waiting Queue (FIFO). When any vehicle
exits, BFS re-runs to find the newly freed nearest slot and the front of
the queue is dequeued and assigned to it.

**Q: Why HashMap for vehicle records?**
A: Average O(1) time complexity for insert, search, and delete by
registration number, compared to O(n) for a list.

**Q: How is the graph represented internally?**
A: As an adjacency list — a `HashMap<String, List<Edge>>` where each `Edge`
stores the neighboring node id and the road distance (weight).

**Q: What is the time complexity of Dijkstra here?**
A: O((V + E) log V) using a priority queue, where V = nodes (14) and
E = edges (13 in this layout).

**Q: How would you extend this project?**
A: Multi-floor parking (extra graph layer), parking fee calculation based
on entry/exit time, and reservation system for VIP slots (already
partially implemented via the `reserved` flag on `ParkingSlot`).

## 5. Demo Script (2–3 minutes)

1. Open **Parking Map** – explain the graph (entrance, intersections, slots,
   colors: green = vacant, red = occupied, amber = reserved/VIP).
2. Go to **Vehicle Entry** – register 2–3 vehicles, point out slots turning
   red on the map (BFS allocation).
3. Go to **Route Finder** – select an allocated slot, click "Find Shortest
   Route (Dijkstra)" – show the highlighted red path and total distance.
   Then click "Verify Layout Connectivity (DFS)" – show traversal order.
4. Register more vehicles until the parking is full – show the **Waiting
   Queue** tab filling up.
5. Go to **Vehicle Exit** – exit one vehicle – show the waiting vehicle
   automatically allocated.
6. Show **Reports** tab (Merge Sort by usage) and **Activity History**
   (Stack, most recent first).
