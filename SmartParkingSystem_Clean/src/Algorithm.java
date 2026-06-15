import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

public class Algorithm {

    public static String bfsNearestVacantSlot(Graph graph, String start, Map<String, ParkingSlot> slots) {
        Queue<String> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            ParkingSlot slot = slots.get(current);
            if (slot != null && !slot.isOccupied() && !slot.isReserved()) {
                return current;
            }

            for (Graph.Edge edge : graph.getNeighbors(current)) {
                if (!visited.contains(edge.to)) {
                    visited.add(edge.to);
                    queue.add(edge.to);
                }
            }
        }
        return null;
    }

    public static List<String> dfsTraversal(Graph graph, String start) {
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        dfsHelper(graph, start, visited, result);
        return result;
    }

    private static void dfsHelper(Graph graph, String node, Set<String> visited, List<String> result) {
        visited.add(node);
        result.add(node);
        for (Graph.Edge edge : graph.getNeighbors(node)) {
            if (!visited.contains(edge.to)) {
                dfsHelper(graph, edge.to, visited, result);
            }
        }
    }

    public static List<String> dijkstraShortestPath(Graph graph, String start, String end) {
        Map<String, Integer> distance = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String nodeId : graph.getAllNodeIds()) {
            distance.put(nodeId, Integer.MAX_VALUE);
        }
        distance.put(start, 0);

        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingInt(distance::get));
        pq.add(start);

        while (!pq.isEmpty()) {
            String current = pq.poll();
            if (visited.contains(current)) continue;
            visited.add(current);

            if (current.equals(end)) break;

            for (Graph.Edge edge : graph.getNeighbors(current)) {
                int newDist = distance.get(current) + edge.weight;
                if (newDist < distance.get(edge.to)) {
                    distance.put(edge.to, newDist);
                    previous.put(edge.to, current);
                    pq.add(edge.to);
                }
            }
        }

        List<String> path = new ArrayList<>();
        if (distance.get(end) == Integer.MAX_VALUE) {
            return path;
        }
        String current = end;
        while (current != null) {
            path.add(0, current);
            current = previous.get(current);
        }
        return path;
    }

    public static int getPathDistance(Graph graph, List<String> path) {
        int total = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            for (Graph.Edge edge : graph.getNeighbors(path.get(i))) {
                if (edge.to.equals(path.get(i + 1))) {
                    total += edge.weight;
                    break;
                }
            }
        }
        return total;
    }

    public static void mergeSort(List<ParkingSlot> list, Comparator<ParkingSlot> comparator) {
        if (list.size() <= 1) return;

        int mid = list.size() / 2;
        List<ParkingSlot> left = new ArrayList<>(list.subList(0, mid));
        List<ParkingSlot> right = new ArrayList<>(list.subList(mid, list.size()));

        mergeSort(left, comparator);
        mergeSort(right, comparator);
        merge(list, left, right, comparator);
    }

    private static void merge(List<ParkingSlot> list, List<ParkingSlot> left,
                               List<ParkingSlot> right, Comparator<ParkingSlot> comparator) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                list.set(k++, left.get(i++));
            } else {
                list.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) list.set(k++, left.get(i++));
        while (j < right.size()) list.set(k++, right.get(j++));
    }

    public static Vehicle linearSearchVehicle(List<Vehicle> vehicles, String regNo) {
        for (Vehicle v : vehicles) {
            if (v.getRegNo().equalsIgnoreCase(regNo)) {
                return v;
            }
        }
        return null;
    }
}
