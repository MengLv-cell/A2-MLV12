/**
 * Represents a ride that can close temporarily for safety inspection.
 */
public final class Ride extends Attraction implements Inspectable {
    private final InspectionStatus inspection = new InspectionStatus();

    /**
     * Creates a ride with the given capacity.
     *
     * @param id ride identifier
     * @param name ride name
     * @param batchCapacity maximum riders per cycle
     */
    public Ride(String id, String name, int batchCapacity) {
        super(id, name, batchCapacity);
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
    public boolean beginInspection() {
        return inspection.begin(getName());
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
    public String getLastInspectionResult() {
        return inspection.getLastResult();
    }
}