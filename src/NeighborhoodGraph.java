import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class NeighborhoodGraph {
    private final Map<String, List<String>> adjacency = new HashMap<>();

    public void addNeighborhood(String name) {
        adjacency.putIfAbsent(name, new ArrayList<>());
    }

    public void addRoad(String a, String b) {
        validateNeighborhoods(a, b);

        List<String> neighborsA = adjacency.get(a);
        List<String> neighborsB = adjacency.get(b);

        if (!neighborsA.contains(b)) {
            neighborsA.add(b);
        }
        if (!neighborsB.contains(a)) {
            neighborsB.add(a);
        }
    }

    public void removeRoad(String a, String b) {
        validateNeighborhoods(a, b);

        adjacency.get(a).remove(b);
        adjacency.get(b).remove(a);
    }

    public List<String> bfsOrder(String start) {
        List<String> order = new ArrayList<>();
        if (!adjacency.containsKey(start)) {
            return order;
        }

        Set<String> visited = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>();

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            order.add(current);

            for (String neighbor : adjacency.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        return order;
    }

    public List<String> dfsOrder(String start) {
        List<String> order = new ArrayList<>();
        if (!adjacency.containsKey(start)) {
            return order;
        }

        Set<String> visited = new HashSet<>();
        dfsRecursive(start, visited, order);
        return order;
    }

    private void dfsRecursive(String current, Set<String> visited, List<String> order) {
        visited.add(current);
        order.add(current);

        for (String neighbor : adjacency.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsRecursive(neighbor, visited, order);
            }
        }
    }

    public List<String> shortestPath(String from, String to) {
        if (!adjacency.containsKey(from) || !adjacency.containsKey(to)) {
            return Collections.emptyList();
        }
        if (from.equals(to)) {
            return List.of(from);
        }

        Map<String, String> cameFrom = new HashMap<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>();

        visited.add(from);
        queue.add(from);

        boolean found = false;
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(to)) {
                found = true;
                break;
            }

            for (String neighbor : adjacency.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    cameFrom.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        if (!found) {
            return Collections.emptyList();
        }

        List<String> path = new ArrayList<>();
        String step = to;
        while (step != null) {
            path.add(step);
            step = cameFrom.get(step);
        }
        Collections.reverse(path);
        return path;
    }

    private void validateNeighborhoods(String a, String b) {
        if (!adjacency.containsKey(a) || !adjacency.containsKey(b)) {
            throw new IllegalArgumentException("Unknown neighborhood: " + a + " or " + b);
        }
    }
}