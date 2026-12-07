/**
 * Represents a scheduled performance at the park.
 */
public final class Show extends Attraction {
    /**
     * Creates a new show before its first performance.
     *
     * @param id show identifier
     * @param name show name
     * @param batchCapacity maximum audience members per performance
     */
    public Show(String id, String name, int batchCapacity) {
        this(id, name, batchCapacity, 0);
    }

    /**
     * Recreates a show with its backed-up cycle count.
     *
     * @param id show identifier
     * @param name show name
     * @param batchCapacity maximum audience members per performance
     * @param completedCycles performances already completed
     */
    Show(String id, String name, int batchCapacity, int completedCycles) {
        super(id, name, batchCapacity, completedCycles);
    }

    /** Allows a performance even when nobody is waiting. */
    @Override
    protected String typeSpecificRefusal() {
        return null;
    }
}

