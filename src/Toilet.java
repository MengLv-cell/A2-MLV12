import java.util.Objects;

/**
 * Represents a park toilet that can close temporarily for inspection.
 */
public final class Toilet implements Inspectable {
    private final String location;
    private final InspectionStatus inspection = new InspectionStatus();

    /**
     * Creates a toilet at a named location.
     *
     * @param location location shown to visitors
     */
    public Toilet(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Toilet location must not be blank.");
        }
        this.location = location.strip();
    }

    /**
     * Attempts to use the toilet and reports whether access is allowed.
     *
     * @param visitor visitor requesting access
     * @return true if the toilet is open
     */
    public boolean tryUse(Visitor visitor) {
        Objects.requireNonNull(visitor, "Visitor is required.");

        boolean open = !isUnderInspection();
        String result = open ? "access granted." : "access refused while closed.";
        System.out.println("[TOILET] " + location + " / visitor " + visitor.getId()
                + ": " + result);
        return open;
    }

    /** {@inheritDoc} */
    @Override
    public boolean beginInspection(Staff inspector) {
        return inspection.begin(location + " toilet", inspector);
    }

    /** {@inheritDoc} */
    @Override
    public void finishInspection(String result) {
        inspection.finish(location + " toilet", result);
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

    /** Displays the location and current access status. */
    @Override
    public String toString() {
        return "Toilet[location=" + location + ", open=" + !isUnderInspection() + "]";
    }
}