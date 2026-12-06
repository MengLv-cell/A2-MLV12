import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Registers attractions and reports park-wide attendance.
 */
public final class ThemePark {
    // A map allows direct ID lookup and keeps reports in registration order.
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();

    /**
     * Registers an attraction under its unique ID.
     *
     * @param attraction attraction to register
     * @return true if registered, or false if the ID was already in use
     */
    public boolean register(Attraction attraction) {
        Objects.requireNonNull(attraction, "Attraction is required.");
        String id = attraction.getId();

        if (attractions.putIfAbsent(id, attraction) != null) {
            System.out.println("[PARK] Registration refused: duplicate ID " + id + ".");
            return false;
        }

        System.out.println("[PARK] Registered " + attraction);
        return true;
    }

    /**
     * Looks up an attraction by ID and reports the result.
     *
     * @param id attraction identifier
     * @return the attraction, or null if the ID is unknown
     */
    public Attraction findAttraction(String id) {
        Attraction attraction = attractions.get(id);
        if (attraction == null) {
            System.out.println("[PARK] Lookup " + id + ": not found.");
        } else {
            System.out.println("[PARK] Lookup " + id + ": " + attraction.getName());
        }
        return attraction;
    }

    /** Returns a copy of the registered attractions in registration order. */
    public List<Attraction> attractionsSnapshot() {
        return new ArrayList<>(attractions.values());
    }

    /** Prints each attraction's service count, including repeat visits. */
    public void printSeatCounts() {
        for (Attraction attraction : attractions.values()) {
            System.out.println("[PARK] " + attraction.getId()
                    + " served seats: " + attraction.getServedCount());
        }
    }

    /** Counts all service events across the park, including repeat visits. */
    public int countAllSeats() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getServedCount();
        }
        return total;
    }

    /** Counts each visitor ID once across all attractions' visit histories. */
    public int countDistinctVisitors() {
        Set<Visitor> distinctVisitors = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinctVisitors.addAll(attraction.historySnapshot());
        }
        return distinctVisitors.size();
    }
}