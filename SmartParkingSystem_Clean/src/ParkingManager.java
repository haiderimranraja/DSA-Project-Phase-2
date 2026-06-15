import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Stack;

public class ParkingManager {

    public static final String ENTRANCE = "ENTRANCE";

    private final Graph graph;
    private final Map<String, ParkingSlot> slots;
    private final Map<String, Vehicle> vehicleRecords;
    private final Queue<Vehicle> waitingQueue;
    private final Stack<String> activityLog;

    public ParkingManager() {
        this.graph = buildParkingGraph();
        this.slots = initializeSlots();
        this.vehicleRecords = new LinkedHashMap<>();
        this.waitingQueue = new LinkedList<>();
        this.activityLog = new Stack<>();
    }

    private Graph buildParkingGraph() {
        Graph g = new Graph();

        g.addNode(new Node(ENTRANCE, Node.Type.ENTRANCE, 40, 250));
        g.addNode(new Node("A", Node.Type.INTERSECTION, 200, 250));
        g.addNode(new Node("B", Node.Type.INTERSECTION, 400, 250));
        g.addNode(new Node("C", Node.Type.INTERSECTION, 600, 250));

        g.addNode(new Node("S1", Node.Type.SLOT, 120, 90));
        g.addNode(new Node("S2", Node.Type.SLOT, 200, 90));
        g.addNode(new Node("S3", Node.Type.SLOT, 280, 90));

        g.addNode(new Node("S4", Node.Type.SLOT, 360, 90));
        g.addNode(new Node("S5", Node.Type.SLOT, 430, 90));
        g.addNode(new Node("S6", Node.Type.SLOT, 500, 90));

        g.addNode(new Node("S7", Node.Type.SLOT, 560, 90));
        g.addNode(new Node("S8", Node.Type.SLOT, 630, 90));
        g.addNode(new Node("S9", Node.Type.SLOT, 690, 90));
        g.addNode(new Node("S10", Node.Type.SLOT, 750, 90));

        g.addEdge(ENTRANCE, "A", 5);
        g.addEdge("A", "B", 4);
        g.addEdge("B", "C", 4);

        g.addEdge("A", "S1", 2);
        g.addEdge("A", "S2", 2);
        g.addEdge("A", "S3", 3);

        g.addEdge("B", "S4", 2);
        g.addEdge("B", "S5", 2);
        g.addEdge("B", "S6", 3);

        g.addEdge("C", "S7", 2);
        g.addEdge("C", "S8", 2);
        g.addEdge("C", "S9", 3);
        g.addEdge("C", "S10", 3);

        return g;
    }

    private Map<String, ParkingSlot> initializeSlots() {
        Map<String, ParkingSlot> map = new LinkedHashMap<>();
        for (int i = 1; i <= 10; i++) {
            String id = "S" + i;
            boolean reserved = (i == 1 || i == 2);
            map.put(id, new ParkingSlot(id, reserved));
        }
        return map;
    }

    public String registerVehicle(Vehicle vehicle) {
        if (vehicleRecords.containsKey(vehicle.getRegNo())) {
            return "ERROR: Vehicle " + vehicle.getRegNo() + " is already parked.";
        }

        String nearestSlot = Algorithm.bfsNearestVacantSlot(graph, ENTRANCE, slots);

        if (nearestSlot != null) {
            slots.get(nearestSlot).occupy(vehicle.getRegNo());
            vehicle.setAssignedSlot(nearestSlot);
            vehicleRecords.put(vehicle.getRegNo(), vehicle);
            activityLog.push("ENTRY: " + vehicle.getRegNo() + " -> Allocated Slot " + nearestSlot);
            return "Vehicle " + vehicle.getRegNo() + " allocated to slot " + nearestSlot + ".";
        } else {
            waitingQueue.add(vehicle);
            activityLog.push("QUEUE: " + vehicle.getRegNo() + " added to waiting queue (parking full)");
            return "Parking full. Vehicle " + vehicle.getRegNo() + " added to waiting queue at position "
                    + waitingQueue.size() + ".";
        }
    }

    public String exitVehicle(String regNo) {
        regNo = regNo.toUpperCase();
        Vehicle vehicle = vehicleRecords.get(regNo);

        if (vehicle == null) {
            return "ERROR: Vehicle " + regNo + " not found in parking records.";
        }

        String freedSlot = vehicle.getAssignedSlot();
        slots.get(freedSlot).vacate();
        vehicleRecords.remove(regNo);
        activityLog.push("EXIT: " + regNo + " -> Freed Slot " + freedSlot);

        StringBuilder result = new StringBuilder();
        result.append("Vehicle ").append(regNo).append(" exited. Slot ").append(freedSlot).append(" is now free.\n");

        if (!waitingQueue.isEmpty()) {
            Vehicle next = waitingQueue.poll();
            String nearestSlot = Algorithm.bfsNearestVacantSlot(graph, ENTRANCE, slots);
            if (nearestSlot != null) {
                slots.get(nearestSlot).occupy(next.getRegNo());
                next.setAssignedSlot(nearestSlot);
                vehicleRecords.put(next.getRegNo(), next);
                activityLog.push("DEQUEUE: " + next.getRegNo() + " -> Allocated Slot " + nearestSlot);
                result.append("Vehicle ").append(next.getRegNo())
                        .append(" moved from waiting queue to slot ").append(nearestSlot).append(".");
            }
        }

        return result.toString();
    }

    public Vehicle searchVehicleHashMap(String regNo) {
        return vehicleRecords.get(regNo.toUpperCase());
    }

    public Vehicle searchVehicleLinear(String regNo) {
        List<Vehicle> all = new ArrayList<>(vehicleRecords.values());
        return Algorithm.linearSearchVehicle(all, regNo.toUpperCase());
    }

    public List<String> findRouteToSlot(String slotId) {
        return Algorithm.dijkstraShortestPath(graph, ENTRANCE, slotId);
    }

    public int getRouteDistance(List<String> path) {
        return Algorithm.getPathDistance(graph, path);
    }

    public List<String> verifyConnectivity() {
        return Algorithm.dfsTraversal(graph, ENTRANCE);
    }

    public List<ParkingSlot> getSlotsSortedByUsage() {
        List<ParkingSlot> list = new ArrayList<>(slots.values());
        Algorithm.mergeSort(list, Comparator.comparingInt(ParkingSlot::getUsageCount).reversed());
        return list;
    }

    public int getOccupiedCount() {
        int count = 0;
        for (ParkingSlot s : slots.values()) {
            if (s.isOccupied()) count++;
        }
        return count;
    }

    public int getTotalSlots() {
        return slots.size();
    }

    public List<String> getActivityHistory() {
        List<String> history = new ArrayList<>(activityLog);
        java.util.Collections.reverse(history);
        return history;
    }

    public List<Vehicle> getWaitingQueueSnapshot() {
        return new ArrayList<>(waitingQueue);
    }

    public Graph getGraph() {
        return graph;
    }

    public Map<String, ParkingSlot> getSlots() {
        return slots;
    }

    public List<Vehicle> getAllParkedVehicles() {
        return new ArrayList<>(vehicleRecords.values());
    }
}
