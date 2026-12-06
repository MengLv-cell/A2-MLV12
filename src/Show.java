/**
 * Represents a scheduled performance at the park.
 */
public final class Show extends Attraction {
    /**
     * Creates a show with the given audience capacity.
     *
     * @param id show identifier
     * @param name show name
     * @param batchCapacity maximum audience members per performance
     */
    public Show(String id, String name, int batchCapacity) {
        super(id, name, batchCapacity);
    }

    /** Allows a performance even when nobody is waiting. */
    @Override
    protected String typeSpecificRefusal() {
        return null;
    }
}