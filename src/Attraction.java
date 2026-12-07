import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Stores an attraction's shared details, operator, waiting line and visit history.
 */
public abstract class Attraction {
    /** Returned when the attraction refuses to run a cycle. */
    public static final int CYCLE_REFUSED = -1;

    private final String id;
    private final String name;
    private final int batchCapacity;
    private final Queue<Visitor> waitingLine = new LinkedList<>();
    private final List<Visitor> visitHistory = new ArrayList<>();
    private Staff operator;
    private int completedCycles;

    /**
     * Creates a new attraction before its first cycle.
     *
     * @param id attraction identifier
     * @param name name displayed to visitors
     * @param batchCapacity maximum number of visitors served in one cycle
     */
    protected Attraction(String id, String name, int batchCapacity) {
        this(id, name, batchCapacity, 0);
    }

    /**
     * Creates an attraction with a specified starting cycle count.
     *
     * @param id attraction identifier
     * @param name name displayed to visitors
     * @param batchCapacity maximum number of visitors served in one cycle
     * @param completedCycles number of cycles already completed
     */
    protected Attraction(String id, String name, int batchCapacity, int completedCycles) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Attraction ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (batchCapacity < 1) {
            throw new IllegalArgumentException("Batch capacity must be positive.");
        }
        if (completedCycles < 0) {
            throw new IllegalArgumentException("Completed cycles must not be negative.");
        }

        this.id = id.strip();
        this.name = name.strip();
        this.batchCapacity = batchCapacity;
        this.completedCycles = completedCycles;
    }

    /** Returns the identifier used to look up this attraction. */
    public String getId() {
        return id;
    }

    /** Returns the attraction's display name. */
    public String getName() {
        return name;
    }

    /** Returns the maximum number of visitors per cycle. */
    public int getBatchCapacity() {
        return batchCapacity;
    }

    /** Returns the number of cycles that have completed. */
    public int getCompletedCycles() {
        return completedCycles;
    }

    /** Returns the current operator, or null if no one is assigned. */
    public Staff getOperator() {
        return operator;
    }

    /** Assigns a staff member to operate the attraction. */
    public void assignOperator(Staff operator) {
        this.operator = Objects.requireNonNull(operator, "Operator is required.");
        log("Operator assigned: " + operator.getName());
    }

    /** Removes the operator and reports who was removed. */
    public void removeOperator() {
        if (operator == null) {
            log("No operator to remove.");
            return;
        }

        String previousName = operator.getName();
        operator = null;
        log("Operator removed: " + previousName);
    }

    /** Adds a visitor to the back of the waiting line. */
    public void joinLine(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor is required.");
        waitingLine.offer(visitor);
        log(visitor.getName() + " joined at position " + waitingLine.size() + ".");
    }

    /**
     * Removes the visitor at the front of the waiting line.
     *
     * @return the first visitor, or {@code null} if the line is empty
     */
    public Visitor takeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            log("Nobody is waiting.");
        } else {
            log("Next visitor taken from the front: " + next.getName() + ".");
        }
        return next;
    }

    /** Prints the line in arrival order without removing anyone. */
    public void printWaitingLine() {
        printVisitors("Waiting line (" + waitingLine.size() + "):", waitingLine);
    }

    /** Returns a copy of the line in arrival order. */
    public List<Visitor> waitingSnapshot() {
        return new ArrayList<>(waitingLine);
    }

    /** Appends one visit, retaining repeat visits by the same person. */
    public void recordVisit(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor is required.");
        visitHistory.add(visitor);
        log("Recorded visit for " + visitor.getName() + " (ID " + visitor.getId() + ").");
    }

    /** Checks whether this visitor ID appears in the history and reports the result. */
    public boolean hasServed(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor is required.");
        boolean found = visitHistory.contains(visitor);
        log("Has served visitor " + visitor.getId() + ": " + found);
        return found;
    }

    /** Returns the number of service events, including repeat visits. */
    public int getServedCount() {
        return visitHistory.size();
    }

    /** Returns a copy of the history in service order. */
    public List<Visitor> historySnapshot() {
        return new ArrayList<>(visitHistory);
    }

    /** Prints the history in the order in which visits occurred. */
    public void printVisitHistory() {
        printVisitors("Visit history (" + getServedCount() + "):", visitHistory);
    }

    /** Prints and returns a history copy sorted by age. */
    public List<Visitor> historyByAge() {
        List<Visitor> sorted = historySnapshot();
        Collections.sort(sorted);
        printVisitors("Visit history by age:", sorted);
        return sorted;
    }

    /** Prints and returns a history copy sorted by name, then hometown. */
    public List<Visitor> historyByNameAndHomeTown() {
        List<Visitor> sorted = historySnapshot();
        sorted.sort(Comparator.comparing(Visitor::getName)
                .thenComparing(Visitor::getHomeTown));
        printVisitors("Visit history by name and hometown:", sorted);
        return sorted;
    }

    /**
     * Runs one cycle using the attraction's operating rules.
     *
     * @return the number of visitors served, or {@link #CYCLE_REFUSED} on refusal
     */
    public final int runCycle() {
        if (operator == null) {
            log("Cycle refused: no operator assigned.");
            return CYCLE_REFUSED;
        }

        String refusal = typeSpecificRefusal();
        if (refusal != null) {
            log("Cycle refused: " + refusal + ".");
            return CYCLE_REFUSED;
        }

        int admitted = Math.min(batchCapacity, waitingLine.size());
        for (int i = 0; i < admitted; i++) {
            Visitor visitor = takeNextVisitor();
            recordVisit(visitor);
        }

        completedCycles++;
        log("Cycle " + completedCycles + " completed. Visitors served: " + admitted + ".");
        return admitted;
    }

    /**
     * Applies the operating rules for this type of attraction.
     *
     * @return the reason the cycle is refused, or {@code null} if it may run
     */
    protected abstract String typeSpecificRefusal();

    /** Lets subclass rules check whether anyone is waiting. */
    protected final boolean hasVisitorsWaiting() {
        return !waitingLine.isEmpty();
    }

    /** Displays the attraction type, capacity and current operator. */
    @Override
    public String toString() {
        String operatorName = operator == null ? "unassigned" : operator.getName();
        return getClass().getSimpleName() + "[id=" + id + ", name=" + name
                + ", capacity=" + batchCapacity + ", operator=" + operatorName + "]";
    }

    private void printVisitors(String heading, Iterable<Visitor> visitors) {
        log(heading);
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }
    }

    private void log(String message) {
        System.out.println("[" + id + "] " + message);
    }
}