/**
 * Represents a ride that can close temporarily for safety inspection.
 */
public final class Ride extends Attraction implements Inspectable {
    private final InspectionStatus inspection;

    /**
     * Creates a new ride before its first cycle or inspection.
     *
     * @param id ride identifier
     * @param name ride name
     * @param batchCapacity maximum riders per cycle
     */
    public Ride(String id, String name, int batchCapacity) {
        this(id, name, batchCapacity, 0, new InspectionStatus());
    }

    /** Restores a ride with its saved cycle count and inspection state. */
    Ride(String id, String name, int batchCapacity, int completedCycles,
         InspectionStatus inspection) {
        super(id, name, batchCapacity, completedCycles);
        this.inspection = inspection;
    }

    /** Refuses to run while under inspection or when nobody is waiting. */
    @Override
    protected String typeSpecificRefusal() {
        if (isUnderInspection()) {
            return "closed for inspection";
        }
        if (!hasVisitorsWaiting()) {
            return "no visitors waiting";
        }
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public boolean beginInspection(Staff inspector) {
        return inspection.begin(getName(), inspector);
    }

    /** {@inheritDoc} */
    @Override
    public void finishInspection(String result) {
        inspection.finish(getName(), result);
    }

    /** {@inheritDoc} */
    @Override
    public boolean isUnderInspection() {
        return inspection.isUnderInspection();
    }

    /** {@inheritDoc} */
    @Override
    public InspectionRecord getLastInspection() {
        return inspection.getLastInspection();
    }

    /** Returns the current inspector ID, or an empty string if unavailable. */
    String getActiveInspectorId() {
        return inspection.getActiveInspectorId();
    }

    /** Returns the current inspector name, or an empty string if unavailable. */
    String getActiveInspectorName() {
        return inspection.getActiveInspectorName();
    }
}