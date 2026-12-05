/**
 * Represents a ride, such as a roller coaster or Ferris wheel.
 */
public final class Ride extends Attraction {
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
}
