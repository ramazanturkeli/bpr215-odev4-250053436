import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;

public class Main {
    private static final String SARAY = "Saray";
    private static final String KADIPASA = "Kadıpaşa";
    private static final String OBA = "Oba";
    private static final String CIKCILLI = "Cikcilli";
    private static final String TOSMUR = "Tosmur";
    private static final String KESTEL = "Kestel";
    private static final String MAHMUTLAR = "Mahmutlar";
    private static final String KONAKLI = "Konaklı";
    private static final String TURKLER = "Türkler";
    private static final String AVSALLAR = "Avsallar";

    public static void main(String[] args) {
        System.out.println("BPR215 Ödev 4 | Ramazan Faruk Türkeli | 250053436");
        System.out.println();

        List<FaultTicket> tickets = createDailyTickets();

        runHeapExperiment(tickets);
        System.out.println();

        NeighborhoodGraph graph = buildNeighborhoodGraph();
        printGraphDiagnostics(graph);
        System.out.println();

        MinHeap<FaultTicket> simulationHeap = new MinHeap<>();
        for (FaultTicket ticket : tickets) {
            simulationHeap.insert(ticket);
        }

        runSimulation(graph, simulationHeap, tickets);
    }

    private static List<FaultTicket> createDailyTickets() {
        List<FaultTicket> tickets = new ArrayList<>();
        tickets.add(new FaultTicket(KESTEL, "Trafo arızası", 1));
        tickets.add(new FaultTicket(OBA, "Sokak lambası yanmıyor", 3));
        tickets.add(new FaultTicket(AVSALLAR, "Su borusu patladı", 1));
        tickets.add(new FaultTicket(TOSMUR, "Elektrik kesintisi", 2));
        tickets.add(new FaultTicket(KONAKLI, "Sinyal direği eğildi", 2));
        tickets.add(new FaultTicket(MAHMUTLAR, "Kablo koptu", 1));
        tickets.add(new FaultTicket(CIKCILLI, "Sayaç arızası", 3));
        tickets.add(new FaultTicket(TURKLER, "Pano yangını riski", 1));
        return tickets;
    }

    private static void runHeapExperiment(List<FaultTicket> tickets) {
        MinHeap<FaultTicket> customHeap = new MinHeap<>();
        Queue<FaultTicket> javaQueue = new PriorityQueue<>();

        for (FaultTicket ticket : tickets) {
            customHeap.insert(ticket);
            javaQueue.add(ticket);
        }

        List<FaultTicket> customOrder = new ArrayList<>();
        List<FaultTicket> javaOrder = new ArrayList<>();

        while (!customHeap.isEmpty()) {
            customOrder.add(customHeap.removeMin());
        }
        while (!javaQueue.isEmpty()) {
            javaOrder.add(javaQueue.poll());
        }

        System.out.println("=== Heap vs PriorityQueue ===");
        for (int i = 0; i < customOrder.size(); i++) {
            System.out.printf("%d. MinHeap: %-45s | PriorityQueue: %s%n",
                    i + 1, customOrder.get(i), javaOrder.get(i));
        }
        System.out.println("Sıralar aynı mı: " + customOrder.equals(javaOrder));
    }

    private static NeighborhoodGraph buildNeighborhoodGraph() {
        NeighborhoodGraph graph = new NeighborhoodGraph();

        graph.addNeighborhood(SARAY);
        graph.addNeighborhood(KADIPASA);
        graph.addNeighborhood(OBA);
        graph.addNeighborhood(CIKCILLI);
        graph.addNeighborhood(TOSMUR);
        graph.addNeighborhood(KESTEL);
        graph.addNeighborhood(MAHMUTLAR);
        graph.addNeighborhood(KONAKLI);
        graph.addNeighborhood(TURKLER);
        graph.addNeighborhood(AVSALLAR);

        graph.addRoad(SARAY, KADIPASA);
        graph.addRoad(SARAY, OBA);
        graph.addRoad(SARAY, CIKCILLI);
        graph.addRoad(KADIPASA, KONAKLI);
        graph.addRoad(KONAKLI, TURKLER);
        graph.addRoad(TURKLER, AVSALLAR);
        graph.addRoad(OBA, CIKCILLI);
        graph.addRoad(OBA, TOSMUR);
        graph.addRoad(TOSMUR, KESTEL);
        graph.addRoad(KESTEL, MAHMUTLAR);
        graph.addRoad(CIKCILLI, KESTEL);

        return graph;
    }

    private static void printGraphDiagnostics(NeighborhoodGraph graph) {
        System.out.println("=== Graf Gezinme ve En Kısa Yollar ===");
        System.out.println("BFS (Saray): " + graph.bfsOrder(SARAY));
        System.out.println("DFS (Saray): " + graph.dfsOrder(SARAY));
        System.out.println("Saray -> Mahmutlar: " + graph.shortestPath(SARAY, MAHMUTLAR));
        System.out.println("Saray -> Avsallar: " + graph.shortestPath(SARAY, AVSALLAR));
    }

    private static void runSimulation(
            NeighborhoodGraph graph,
            MinHeap<FaultTicket> heap,
            List<FaultTicket> allTickets
    ) {
        System.out.println("=== Gün Simülasyonu ===");
        String currentLocation = SARAY;
        int totalRoadsPassed = 0;
        int completedCount = 0;
        boolean closuresApplied = false;

        List<FaultTicket> deferredTickets = new ArrayList<>();

        while (!heap.isEmpty()) {
            FaultTicket ticket = heap.removeMin();
            String target = ticket.getNeighborhood();
            List<String> path = graph.shortestPath(currentLocation, target);

            if (path.isEmpty()) {
                System.out.println("Talep " + ticket + " -> ulaşılamıyor, ertelendi (ekip " + currentLocation + " noktasında kaldı).");
                deferredTickets.add(ticket);
            } else {
                int roads = path.size() - 1;
                totalRoadsPassed += roads;
                currentLocation = target;
                completedCount++;
                System.out.println("Talep " + ticket + " | Rota: " + String.join(" -> ", path) + " | Yol: " + roads);
            }

            if (!closuresApplied && completedCount == 1) {
                graph.removeRoad(TURKLER, AVSALLAR);
                graph.removeRoad(CIKCILLI, KESTEL);
                closuresApplied = true;
                System.out.println("DUYURU: Yol kapanmaları uygulandı -> " + TURKLER + " - " + AVSALLAR + " ve " + CIKCILLI + " - " + KESTEL);
                System.out.println("Güncel Saray -> Mahmutlar yolu: " + graph.shortestPath(SARAY, MAHMUTLAR));
            }
        }

        System.out.println();
        System.out.println("=== Gün Sonu Özeti ===");
        System.out.println("Toplam geçilen yol sayısı: " + totalRoadsPassed);
        System.out.println("Ertelenen talepler: " + (deferredTickets.isEmpty() ? "Yok" : deferredTickets));

        Map<Integer, Integer> priorityCounts = new TreeMap<>();
        for (FaultTicket ticket : allTickets) {
            int priority = ticket.getPriority();
            priorityCounts.put(priority, priorityCounts.getOrDefault(priority, 0) + 1);
        }
        System.out.println("Önceliklere göre talep sayıları: " + priorityCounts);
    }
}