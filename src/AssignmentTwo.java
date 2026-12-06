import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs the scripted demonstrations for the theme park.
 */
public final class AssignmentTwo {
    private AssignmentTwo() {
    }

    /** Runs the completed parts of the park simulation. */
    public static void main(String[] args) {
        // Part 1: Model staff and visitors.
        demonstratePeople();

        // Part 2: Model attractions and demonstrate inspections.
        demonstrateAttractions();

        // Part 3: Demonstrate the FIFO waiting line.
        demonstrateWaitingLine();

        // Part 4: Record, search and sort visit history.
        demonstrateVisitHistory();

        // Part 5: Operate rides and shows one cycle at a time.
        demonstrateOperatingCycles();

        // Part 6: Register attractions and report park-wide attendance.
        demonstrateParkManagement();
    }

    private static void demonstratePeople() {
        System.out.println("========== PART 1 | Modelling people ==========");

        Staff operator = new Staff("0101", "Tom Smith", 32, "Ride operator");
        Staff inspector = new Staff("0102", "Amy Lee", 28, "Safety inspector", false);
        System.out.println(operator);
        System.out.println(inspector);

        inspector.setOnDuty(true);
        check("Staff duty status can change", inspector.isOnDuty());

        Visitor alex = new Visitor("0201", "Alex", 28, "Sydney");
        Visitor bri = new Visitor("0202", "Bri", 12, "Perth");
        Visitor cameron = new Visitor("0203", "Cameron", 18, "Brisbane");

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(alex);
        visitors.add(bri);
        visitors.add(cameron);

        printVisitors("Before sorting:", visitors);
        Collections.sort(visitors);
        printVisitors("After sorting:", visitors);
        check("Visitors are sorted by age: 12, 18, 28",
                visitors.get(0) == bri
                        && visitors.get(1) == cameron
                        && visitors.get(2) == alex);

        Visitor anotherAlex = new Visitor("0201", "Alex", 28, "Sydney");
        check("Separate visitor objects with the same ID represent the same person",
                alex != anotherAlex
                        && alex.equals(anotherAlex)
                        && alex.hashCode() == anotherAlex.hashCode());

        try {
            new Visitor("V201", "Invalid visitor", 20, "Sydney");
            throw new IllegalStateException("An invalid ID was accepted.");
        } catch (IllegalArgumentException exception) {
            System.out.println("[PASS] Invalid visitor ID rejected: " + exception.getMessage());
        }
    }

    private static void demonstrateAttractions() {
        System.out.println("\n========== PART 2 | Attractions and inspections ==========");

        Ride ride = new Ride("R01", "Sky Wheel", 4);
        Attraction show = new Show("S01", "Light Parade", 12);
        Toilet toilet = new Toilet("North Plaza");

        Staff operator = new Staff("0101", "Tom Smith", 32, "Ride operator");
        Staff inspector = new Staff("0102", "Amy Lee", 28, "Safety inspector");
        Visitor visitor = new Visitor("0201", "Alex", 28, "Sydney");

        System.out.println(ride);
        System.out.println(show);
        System.out.println(toilet);

        ride.assignOperator(operator);
        check("Ride has its assigned operator", ride.getOperator() == operator);
        ride.removeOperator();
        check("Ride operator can be removed", ride.getOperator() == null);
        check("Show has no inspection capability", !(show instanceof Inspectable));

        boolean rideInspected = inspector.performInspection(
                ride,
                "Safety check complete",
                () -> check("Ride is closed during inspection", ride.isUnderInspection()));
        check("Ride reopens and retains its inspection result",
                rideInspected
                        && !ride.isUnderInspection()
                        && "Safety check complete".equals(ride.getLastInspectionResult()));

        boolean toiletInspected = inspector.performInspection(
                toilet,
                "Facilities checked",
                () -> check("Toilet refuses access while closed", !toilet.tryUse(visitor)));
        check("Toilet reopens and retains its inspection result",
                toiletInspected
                        && toilet.tryUse(visitor)
                        && "Facilities checked".equals(toilet.getLastInspectionResult()));

        inspector.setOnDuty(false);
        boolean secondInspection = inspector.performInspection(
                toilet,
                "Second check",
                () -> {
                    throw new IllegalStateException("Off-duty inspection should not have started.");
                });
        check("Off-duty staff cannot start an inspection",
                !secondInspection && !toilet.isUnderInspection());
    }

    private static void demonstrateWaitingLine() {
        System.out.println("\n========== PART 3 | FIFO waiting line ==========");

        Attraction ride = new Ride("R03", "River Boats", 2);
        Visitor first = new Visitor("0301", "Alex", 28, "Sydney");
        Visitor second = new Visitor("0302", "Bri", 12, "Perth");
        Visitor third = new Visitor("0303", "Cameron", 18, "Brisbane");

        ride.joinLine(first);
        ride.joinLine(second);
        ride.joinLine(third);

        ride.printWaitingLine();
        check("All three visitors can queue in arrival order",
                ride.waitingSnapshot().equals(List.of(first, second, third)));

        check("The first arrival is taken first", ride.takeNextVisitor() == first);

        ride.printWaitingLine();
        check("The remaining visitors keep their arrival order",
                ride.waitingSnapshot().equals(List.of(second, third)));

        Visitor next = ride.takeNextVisitor();
        Visitor last = ride.takeNextVisitor();
        check("The second and third arrivals are taken in order",
                next == second && last == third);

        check("An empty line has no next visitor",
                ride.takeNextVisitor() == null && ride.waitingSnapshot().isEmpty());
    }

    private static void demonstrateVisitHistory() {
        System.out.println("\n========== PART 4 | Visit history ==========");

        Attraction show = new Show("S04", "Lantern Stage", 6);
        Visitor alexPerth = new Visitor("0401", "Alex", 43, "Perth");
        Visitor alexDarwin = new Visitor("0402", "Alex", 30, "Darwin");
        Visitor sam = new Visitor("0403", "Sam", 18, "Hobart");

        show.recordVisit(alexPerth);
        show.recordVisit(sam);
        show.recordVisit(alexDarwin);
        show.recordVisit(alexPerth);

        show.printVisitHistory();
        check("Four visits are recorded, including the repeat visit",
                show.getServedCount() == 4);

        Visitor sameId = new Visitor("0401", "Alex", 43, "Perth");
        check("History finds a separate visitor object with the same ID",
                show.hasServed(sameId));

        Visitor unknown = new Visitor("0499", "Alex", 43, "Perth");
        check("Same name and age do not match a different ID",
                !show.hasServed(unknown));

        List<Visitor> byAge = show.historyByAge();
        check("Age order is 18, 30, 43, 43",
                byAge.equals(List.of(sam, alexDarwin, alexPerth, alexPerth)));

        List<Visitor> byNameAndHomeTown = show.historyByNameAndHomeTown();
        check("Visitors named Alex are ordered by hometown",
                byNameAndHomeTown.equals(List.of(alexDarwin, alexPerth, alexPerth, sam)));

        check("Sorting leaves the original service order intact",
                show.historySnapshot().equals(List.of(alexPerth, sam, alexDarwin, alexPerth)));
    }

    private static void demonstrateOperatingCycles() {
        System.out.println("\n========== PART 5 | Operating cycles ==========");

        Ride ride = new Ride("R05", "Twin Rapids", 2);
        Attraction show = new Show("S05", "Bird Theatre", 3);
        Staff rideOperator = new Staff("0101", "Tom Smith", 32, "Ride operator");
        Staff inspector = new Staff("0102", "Amy Lee", 28, "Safety inspector");
        Staff showOperator = new Staff("0103", "Jules Park", 34, "Show operator");

        Visitor first = new Visitor("0501", "Riley", 25, "Perth");
        Visitor second = new Visitor("0502", "Casey", 19, "Darwin");
        Visitor third = new Visitor("0503", "Jordan", 34, "Hobart");
        List<Visitor> originalLine = List.of(first, second, third);

        ride.joinLine(first);
        ride.joinLine(second);
        ride.joinLine(third);
        printCycleState("Ride before operation", ride);

        int refusedWithoutOperator = ride.runCycle();
        check("A ride without an operator refuses without changing its state",
                refusedWithoutOperator == Attraction.CYCLE_REFUSED
                        && ride.getCompletedCycles() == 0
                        && ride.getServedCount() == 0
                        && ride.waitingSnapshot().equals(originalLine));

        ride.assignOperator(rideOperator);
        boolean inspected = inspector.performInspection(ride, "Track checked", () -> {
            int refusedWhileClosed = ride.runCycle();
            check("A ride closed for inspection keeps all visitors waiting",
                    refusedWhileClosed == Attraction.CYCLE_REFUSED
                            && ride.getCompletedCycles() == 0
                            && ride.getServedCount() == 0
                            && ride.waitingSnapshot().equals(originalLine));
        });
        check("The ride can reopen after inspection", inspected && !ride.isUnderInspection());

        int firstBatch = ride.runCycle();
        check("The first ride cycle serves the first two visitors",
                firstBatch == 2
                        && ride.getCompletedCycles() == 1
                        && ride.historySnapshot().equals(List.of(first, second))
                        && ride.waitingSnapshot().equals(List.of(third)));
        printCycleState("Ride after its first cycle", ride);

        int secondBatch = ride.runCycle();
        check("The second ride cycle serves the remaining visitor",
                secondBatch == 1
                        && ride.getCompletedCycles() == 2
                        && ride.historySnapshot().equals(originalLine)
                        && ride.waitingSnapshot().isEmpty());

        int refusedWhenEmpty = ride.runCycle();
        check("An empty ride queue does not add a cycle or a visit",
                refusedWhenEmpty == Attraction.CYCLE_REFUSED
                        && ride.getCompletedCycles() == 2
                        && ride.getServedCount() == 3);
        printCycleState("Ride after its second cycle and empty-queue attempt", ride);

        show.joinLine(second);
        printCycleState("Show before operation", show);

        int showRefused = show.runCycle();
        check("A show also requires an operator",
                showRefused == Attraction.CYCLE_REFUSED
                        && show.getCompletedCycles() == 0
                        && show.getServedCount() == 0
                        && show.waitingSnapshot().equals(List.of(second)));

        show.assignOperator(showOperator);
        int audience = show.runCycle();
        check("The first performance serves its waiting visitor",
                audience == 1
                        && show.getCompletedCycles() == 1
                        && show.waitingSnapshot().isEmpty()
                        && show.historySnapshot().equals(List.of(second)));

        int emptyPerformance = show.runCycle();
        check("An empty show adds a cycle and serves zero visitors",
                emptyPerformance == 0
                        && show.getCompletedCycles() == 2
                        && show.historySnapshot().equals(List.of(second)));
        printCycleState("Show after two performances", show);
    }

    private static void demonstrateParkManagement() {
        System.out.println("\n========== PART 6 | Park management ==========");

        ThemePark park = new ThemePark();
        Attraction ride = new Ride("R06", "Cloud Coaster", 2);
        Attraction show = new Show("S06", "Festival Stage", 2);

        boolean rideRegistered = park.register(ride);
        boolean showRegistered = park.register(show);
        check("The park registers both attractions in order",
                rideRegistered && showRegistered
                        && park.attractionsSnapshot().equals(List.of(ride, show)));

        check("ID lookup returns the registered ride",
                park.findAttraction("R06") == ride);

        Attraction duplicate = new Show("R06", "Duplicate ID Test", 8);
        boolean duplicateRegistered = park.register(duplicate);
        check("A duplicate ID does not replace the original attraction",
                !duplicateRegistered && park.findAttraction("R06") == ride);

        check("An unknown attraction ID returns no result",
                park.findAttraction("UNKNOWN") == null);

        ride.assignOperator(new Staff("0101", "Tom Smith", 32, "Ride operator"));
        show.assignOperator(new Staff("0103", "Jules Park", 34, "Show operator"));

        Visitor alex = new Visitor("0601", "Alex", 28, "Sydney");
        Visitor alexAtShow = new Visitor("0601", "Alex", 28, "Sydney");
        Visitor bri = new Visitor("0602", "Bri", 12, "Perth");
        Visitor cameron = new Visitor("0603", "Cameron", 18, "Brisbane");

        // Alex rides twice and also attends the show under the same visitor ID.
        ride.joinLine(alex);
        ride.runCycle();
        ride.joinLine(alex);
        ride.runCycle();

        show.joinLine(alexAtShow);
        show.joinLine(bri);
        show.runCycle();

        // Cameron is still waiting when management takes the attendance report.
        show.joinLine(cameron);
        show.printWaitingLine();

        park.printSeatCounts();
        int totalSeats = park.countAllSeats();
        int distinctVisitors = park.countDistinctVisitors();
        System.out.println("[PARK] Total served seats: " + totalSeats);
        System.out.println("[PARK] Distinct visitors served: " + distinctVisitors);

        check("Two seats on each attraction give four service events",
                ride.getServedCount() == 2
                        && show.getServedCount() == 2
                        && totalSeats == 4);

        check("Repeat visits count once and waiting visitors are excluded",
                distinctVisitors == 2 && show.waitingSnapshot().equals(List.of(cameron)));
    }

    private static void printCycleState(String heading, Attraction attraction) {
        System.out.println("\n" + heading + " | completed cycles: " + attraction.getCompletedCycles());
        attraction.printWaitingLine();
        attraction.printVisitHistory();
    }

    private static void printVisitors(String heading, List<Visitor> visitors) {
        System.out.println(heading);
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }
    }

    private static void check(String description, boolean passed) {
        if (!passed) {
            throw new IllegalStateException("[FAIL] " + description);
        }
        System.out.println("[PASS] " + description);
    }
}