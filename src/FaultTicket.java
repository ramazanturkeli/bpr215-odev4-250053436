public class FaultTicket implements Comparable<FaultTicket> {
    private static int nextTicketNo = 1;

    private final int ticketNo;
    private final String neighborhood;
    private final String description;
    private final int priority;

    public FaultTicket(String neighborhood, String description, int priority) {
        if (priority < 1 || priority > 3) {
            throw new IllegalArgumentException("Invalid priority: " + priority);
        }
        this.ticketNo = nextTicketNo++;
        this.neighborhood = neighborhood;
        this.description = description;
        this.priority = priority;
    }

    public int getTicketNo() {
        return ticketNo;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public int compareTo(FaultTicket other) {
        if (this.priority != other.priority) {
            return Integer.compare(this.priority, other.priority);
        }
        return Integer.compare(this.ticketNo, other.ticketNo);
    }

    @Override
    public String toString() {
        String priorityLabel;
        if (priority == 1) {
            priorityLabel = "ACIL";
        } else if (priority == 2) {
            priorityLabel = "YUKSEK";
        } else {
            priorityLabel = "NORMAL";
        }
        return "#" + ticketNo + " [" + priorityLabel + "] " + neighborhood + " " + description;
    }
}