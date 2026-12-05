import java.util.Objects;

/**
 * Stores the details and operator shared by all park attractions.
 */
public abstract class Attraction {
    private final String id;
    private final String name;
    private final int batchCapacity;
    private Staff operator;

    /**
     * Creates an attraction with validated details and no assigned operator.
     *
     * @param id attraction identifier
     * @param name name displayed to visitors
     * @param batchCapacity maximum number of visitors served in one cycle
     */
    protected Attraction(String id, String name, int batchCapacity) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Attraction ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (batchCapacity < 1) {
            throw new IllegalArgumentException("Batch capacity must be positive.");
        }

        this.id = id.strip();
        this.name = name.strip();
        this.batchCapacity = batchCapacity;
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

    /** Returns the current operator, or null if none is assigned. */
    public Staff getOperator() {
        return operator;
    }

    /** Assigns a staff member to operate the attraction. */
    public void assignOperator(Staff operator) {
        this.operator = Objects.requireNonNull(operator, "Operator is required.");
        System.out.println("[" + id + "] Operator assigned: " + operator.getName());
    }

    /** Removes the operator and reports who was removed. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[" + id + "] No operator to remove.");
            return;
        }

        String previousName = operator.getName();
        operator = null;
        System.out.println("[" + id + "] Operator removed: " + previousName);
    }

    /** Displays the attraction type, capacity and current operator. */
    @Override
    public String toString() {
        String operatorName = operator == null ? "unassigned" : operator.getName();
        return getClass().getSimpleName() + "[id=" + id + ", name=" + name
                + ", capacity=" + batchCapacity + ", operator=" + operatorName + "]";
    }
}





