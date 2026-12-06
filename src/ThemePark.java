import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Registers attractions, reports attendance and coordinates concurrent operation.
 */
public final class ThemePark {
    // Registration order also makes reports and backup records predictable.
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

    /**
     * Runs the registered attractions in parallel and waits for them to finish.
     * The caller finishes configuring the park before starting this method.
     * Each attraction is operated by a single worker during the session.
     *
     * @param attemptsPerAttraction number of cycle attempts for each attraction
     * @return total park-wide service events, including visits before this session
     * @throws InterruptedException if the calling thread is interrupted while waiting
     * @throws ExecutionException if an attraction task fails
     */
    public int runConcurrently(int attemptsPerAttraction)
            throws InterruptedException, ExecutionException {
        if (attemptsPerAttraction < 1) {
            throw new IllegalArgumentException("Each attraction needs at least one cycle attempt.");
        }

        List<Attraction> facilities = attractionsSnapshot();
        if (facilities.isEmpty()) {
            System.out.println("[PARK] No attractions to run. Final served seats: 0.");
            return 0;
        }

        AtomicInteger sharedTotal = new AtomicInteger(countAllSeats());
        List<Callable<Void>> tasks = new ArrayList<>();

        for (Attraction attraction : facilities) {
            tasks.add(() -> {
                String worker = Thread.currentThread().getName();
                System.out.println("[WORKER] " + attraction.getId() + " started on " + worker);

                for (int attempt = 0; attempt < attemptsPerAttraction; attempt++) {
                    if (Thread.currentThread().isInterrupted()) {
                        throw new InterruptedException("Attraction worker interrupted.");
                    }

                    int served = attraction.runCycle();
                    if (served != Attraction.CYCLE_REFUSED) {
                        int totalAtUpdate = sharedTotal.addAndGet(served);
                        System.out.println("[WORKER] " + attraction.getId() + " on " + worker
                                + " added " + served + "; park total at update: " + totalAtUpdate);
                    }
                }

                System.out.println("[WORKER] " + attraction.getId() + " finished on " + worker);
                return null;
            });
        }

        ExecutorService workers = Executors.newFixedThreadPool(facilities.size());
        try {
            List<Future<Void>> results = workers.invokeAll(tasks);
            for (Future<Void> result : results) {
                // Report worker failures to the caller before declaring the session complete.
                result.get();
            }
        } finally {
            workers.shutdown();
        }

        int finalTotal = sharedTotal.get();
        System.out.println("[PARK] Final served seats after all workers finish: " + finalTotal);
        return finalTotal;
    }
}