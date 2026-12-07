import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs the eight scripted demonstrations for the theme park.
 */
public final class AssignmentTwo {
    private AssignmentTwo() {
    }

    /** Runs all eight parts of the park simulation. */
    public static void main(String[] args)
            throws IOException, InterruptedException {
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

        // Part 7: Save, restore and validate a park snapshot.
        demonstrateBackupAndRestore();

        // Part 8: Run attractions concurrently and verify the shared total.
        demonstrateConcurrentOperation();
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
                visitors.get(0) == bri && visitors.get(1) == cameron && visitors.get(2) == alex);

        Visitor dana = new Visitor("0204", "Dana", 28, "Adelaide");
        visitors.add(0, dana);
        Collections.sort(visitors);
        printVisitors("After sorting with two visitors aged 28:", visitors);
        check("Visitors of the same age are ordered by ID",
                visitors.get(2) == alex && visitors.get(3) == dana);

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

        inspector.setName("Amy Chen");
        inspector.setAge(29);
        inspector.setRoleTitle("Senior safety inspector");
        bri.setHomeTown("Fremantle");
        System.out.println(inspector);
        System.out.println(bri);
        check("Valid edits update staff and visitor details while keeping IDs",
                "0102".equals(inspector.getId()) && "Amy Chen".equals(inspector.getName())
                        && inspector.getAge() == 29
                        && "Senior safety inspector".equals(inspector.getRoleTitle())
                        && "0202".equals(bri.getId()) && "Fremantle".equals(bri.getHomeTown()));

        expectInvalidEdit(() -> inspector.setName(" "), "Blank name");
        expectInvalidEdit(() -> inspector.setAge(-1), "Negative age");
        expectInvalidEdit(() -> inspector.setRoleTitle(" "), "Blank job title");
        expectInvalidEdit(() -> bri.setHomeTown(null), "Missing hometown");
        check("Rejected edits leave the previous values intact",
                "Amy Chen".equals(inspector.getName()) && inspector.getAge() == 29
                        && "Senior safety inspector".equals(inspector.getRoleTitle())
                        && "Fremantle".equals(bri.getHomeTown()));
    }

    private static void expectInvalidEdit(Runnable edit, String label) {
        try {
            edit.run();
        } catch (IllegalArgumentException exception) {
            System.out.println("[PASS] " + label + " rejected: " + exception.getMessage());
            return;
        }
        throw new IllegalStateException("[FAIL] Invalid edit accepted: " + label);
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
        ride.assignOperator(new Staff("0103", "Jules Park", 34, "Ride operator"));
        check("Assigning another operator replaces the first",
                "0103".equals(ride.getOperator().getId()));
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

        inspector.setName("Amy Chen");
        check("Ride and toilet remember the inspector's ID and name at inspection time",
                inspectorMatches(ride.getLastInspection(), "0102", "Amy Lee")
                        && inspectorMatches(toilet.getLastInspection(), "0102", "Amy Lee"));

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

    private static boolean inspectorMatches(InspectionRecord record, String id, String name) {
        return record != null && id.equals(record.getInspectorId())
                && name.equals(record.getInspectorName());
    }

    private static void demonstrateWaitingLine() {
        System.out.println("\n========== PART 3 | FIFO waiting line ==========");

        Attraction ride = new Ride("R03", "River Boats", 2);
        Attraction show = new Show("S03", "Light Parade", 4);
        Visitor first = new Visitor("0301", "Alex", 28, "Sydney");
        Visitor second = new Visitor("0302", "Bri", 12, "Perth");
        Visitor third = new Visitor("0303", "Cameron", 18, "Brisbane");

        ride.joinLine(first);
        ride.joinLine(second);
        ride.joinLine(third);
        show.joinLine(third);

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

        show.printWaitingLine();
        check("Serving the ride queue leaves the show's queue untouched",
                show.waitingSnapshot().equals(List.of(third)));
    }

    private static void demonstrateVisitHistory() {
        System.out.println("\n========== PART 4 | Visit history ==========");

        Attraction show = new Show("S04", "Lantern Stage", 6);
        Visitor alexPerth = new Visitor("0401", "Alex", 30, "Perth");
        Visitor alexDarwin = new Visitor("0402", "Alex", 43, "Darwin");
        Visitor sam = new Visitor("0403", "Sam", 18, "Hobart");

        show.recordVisit(alexPerth);
        show.recordVisit(sam);
        show.recordVisit(alexDarwin);
        show.recordVisit(alexPerth);

        show.printVisitHistory();
        check("Four visits are recorded, including the repeat visit",
                show.getServedCount() == 4);

        Visitor sameId = new Visitor("0401", "Alex", 30, "Perth");
        check("History finds a separate visitor object with the same ID",
                show.hasServed(sameId));

        Visitor unknown = new Visitor("0499", "Alex", 30, "Perth");
        check("Same name and age do not match a different ID",
                !show.hasServed(unknown));

        List<Visitor> byAge = show.historyByAge();
        check("Age order is 18, 30, 30, 43",
                byAge.equals(List.of(sam, alexPerth, alexPerth, alexDarwin)));

        List<Visitor> byNameAndHomeTown = show.historyByNameAndHomeTown();
        check("Visitors named Alex are ordered by hometown",
                byNameAndHomeTown.equals(List.of(alexDarwin, alexPerth, alexPerth, sam)));

        check("Sorting leaves the original service order intact",
                show.historySnapshot().equals(List.of(alexPerth, sam, alexDarwin, alexPerth)));
    }

    private static void demonstrateOperatingCycles() {
        System.out.println("\n========== PART 5 | Operating cycles ==========");

        Ride ride = new Ride("R05", "Twin Rapids", 2);
        Attraction show = new Show("S05", "Bird Theatre", 1);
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
        show.joinLine(third);
        printCycleState("Show before operation", show);

        int showRefused = show.runCycle();
        check("A show also requires an operator",
                showRefused == Attraction.CYCLE_REFUSED
                        && show.getCompletedCycles() == 0
                        && show.getServedCount() == 0
                        && show.waitingSnapshot().equals(List.of(second, third)));

        show.assignOperator(showOperator);
        int audience = show.runCycle();
        check("The first performance fills one seat and leaves the next visitor waiting",
                audience == 1
                        && show.getCompletedCycles() == 1
                        && show.waitingSnapshot().equals(List.of(third))
                        && show.historySnapshot().equals(List.of(second)));
        printCycleState("Show after the first performance", show);

        int nextAudience = show.runCycle();
        check("The second performance serves the remaining visitor",
                nextAudience == 1
                        && show.getCompletedCycles() == 2
                        && show.waitingSnapshot().isEmpty()
                        && show.historySnapshot().equals(List.of(second, third)));

        int emptyPerformance = show.runCycle();
        check("An empty show adds a cycle and serves zero visitors",
                emptyPerformance == 0
                        && show.getCompletedCycles() == 3
                        && show.historySnapshot().equals(List.of(second, third)));
        printCycleState("Show after three performances", show);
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

    private static void demonstrateBackupAndRestore() throws IOException {
        System.out.println("\n========== PART 7 | Backup and restore ==========");

        ThemePark original = new ThemePark();
        Ride ride = new Ride("R07", "River, Safari", 2);
        Attraction show = new Show("S07", "Night Stage", 1);

        Staff rideOperator = new Staff("0101", "Tom Smith", 32, "Ride operator");
        Staff showOperator = new Staff("0103", "Jules Park", 34, "Show operator");
        Staff inspector = new Staff("0102", "Amy Lee", 28, "Safety inspector");

        ride.assignOperator(rideOperator);
        show.assignOperator(showOperator);
        original.register(ride);
        original.register(show);

        inspector.performInspection(ride, "Track checked",
                () -> System.out.println("[DEMO] Checking the ride before backup."));

        Visitor repeatVisitor = new Visitor("0701", "Méi, Lin", 38, "Guilin");
        Visitor alex = new Visitor("0702", "Alex", 20, "Perth");
        Visitor lee = new Visitor("0703", "Lee", 27, "Darwin");

        ride.joinLine(repeatVisitor);
        ride.joinLine(alex);
        ride.runCycle();
        ride.joinLine(repeatVisitor);
        ride.runCycle();
        ride.joinLine(lee);
        ride.joinLine(alex);

        show.joinLine(alex);
        show.runCycle();
        show.joinLine(repeatVisitor);
        show.joinLine(lee);
        showOperator.setOnDuty(false);

        int originalServedSeats = original.countAllSeats();
        int originalDistinctVisitors = original.countDistinctVisitors();

        ParkFileStore store = new ParkFileStore();
        Path directory = Files.createTempDirectory("prog2004-park-");
        Path cleanBackup = directory.resolve("park.tsv");
        Path damagedBackup = directory.resolve("park-damaged.tsv");
        Path continuedBackup = directory.resolve("park-continued.tsv");
        Path legacyBackup = directory.resolve("park-v1.tsv");

        try {
            check("A second inspection closes the ride for the backup",
                    ride.beginInspection(inspector));
            check("The park backup is saved", store.save(original, cleanBackup));

            ThemePark restored = store.load(cleanBackup);
            check("The restored park matches all saved fields and visitor order",
                    sameParkSnapshot(original, restored));

            int restoredServedSeats = restored.countAllSeats();
            int restoredDistinctVisitors = restored.countDistinctVisitors();

            System.out.println("[VERIFY] Before backup: served seats = " + originalServedSeats
                    + ", distinct visitors = " + originalDistinctVisitors);
            System.out.println("[VERIFY] After restore: served seats = " + restoredServedSeats
                    + ", distinct visitors = " + restoredDistinctVisitors);

            check("The restored park preserves service and distinct visitor totals",
                    originalServedSeats == 4
                            && originalDistinctVisitors == 2
                            && restoredServedSeats == originalServedSeats
                            && restoredDistinctVisitors == originalDistinctVisitors);

            List<String> damagedLines = Files.readAllLines(cleanBackup, StandardCharsets.UTF_8);
            damagedLines.add(2, "QUEUE\tR07\t7999\tInvalid Age\tbad\tPerth");
            damagedLines.add(3, "QUEUE\tR07\t7998");
            damagedLines.add(4, "QUEUE\tUNKNOWN\t7997\tCasey\t20\tPerth");
            Files.write(damagedBackup, damagedLines, StandardCharsets.UTF_8);

            ThemePark recovered = store.load(damagedBackup);
            check("Damaged lines are skipped and later valid records are restored",
                    sameParkSnapshot(original, recovered));

            ThemePark missing = store.load(directory.resolve("missing.tsv"));
            check("A missing backup is handled", missing.attractionsSnapshot().isEmpty());

            ThemePark unreadable = store.load(directory);
            check("A directory supplied as a backup file is handled",
                    unreadable.attractionsSnapshot().isEmpty());

            Path unavailableDestination = directory.resolve("missing-folder").resolve("park.tsv");
            check("A write failure is reported", !store.save(original, unavailableDestination));

            Ride restoredRide = (Ride) restored.findAttraction("R07");
            check("The restored ride refuses service while its inspection is unfinished",
                    restoredRide != null && restoredRide.isUnderInspection()
                            && restoredRide.runCycle() == Attraction.CYCLE_REFUSED
                            && restoredRide.waitingSnapshot().equals(List.of(lee, alex))
                            && restoredRide.getCompletedCycles() == 2);

            check("The backup keeps the active inspector and the preceding completed inspection",
                    "0102".equals(restoredRide.getActiveInspectorId())
                            && "Amy Lee".equals(restoredRide.getActiveInspectorName())
                            && inspectorMatches(restoredRide.getLastInspection(), "0102", "Amy Lee")
                            && "Track checked".equals(restoredRide.getLastInspectionResult()));

            restoredRide.finishInspection("Brake check complete");
            check("The restored inspection can finish independently of the original",
                    !restoredRide.isUnderInspection() && ride.isUnderInspection()
                            && "Brake check complete".equals(restoredRide.getLastInspectionResult())
                            && inspectorMatches(restoredRide.getLastInspection(), "0102", "Amy Lee"));

            check("The restored ride serves its saved queue and continues its cycle count",
                    restoredRide.runCycle() == 2
                            && restoredRide.getCompletedCycles() == 3
                            && restoredRide.getServedCount() == 5
                            && restoredRide.waitingSnapshot().isEmpty());

            check("Running the restored ride leaves the original park unchanged",
                    ride.getCompletedCycles() == 2
                            && ride.getServedCount() == 3
                            && ride.waitingSnapshot().equals(List.of(lee, alex)));

            restoredRide.joinLine(lee);
            restoredRide.removeOperator();
            check("The continued park backup is saved", store.save(restored, continuedBackup));
            ThemePark reloaded = store.load(continuedBackup);
            check("A second restore keeps the new queue and unassigned operator",
                    sameParkSnapshot(restored, reloaded));

            checkLegacyBackup(store, legacyBackup);
        } finally {
            Files.deleteIfExists(legacyBackup);
            Files.deleteIfExists(continuedBackup);
            Files.deleteIfExists(damagedBackup);
            Files.deleteIfExists(cleanBackup);
            Files.deleteIfExists(directory);
        }
    }


    private static void checkLegacyBackup(ParkFileStore store, Path legacyBackup)
            throws IOException {
        Files.write(legacyBackup, List.of("THEME_PARK_V1",
                "RIDE\tR00\tClassic Ride\t2\t0\tTrack checked\t\t\t\t\t"),
                StandardCharsets.UTF_8);

        ThemePark legacyPark = store.load(legacyBackup);
        Ride legacyRide = (Ride) legacyPark.findAttraction("R00");
        check("A V1 backup restores as open with the old result and unknown inspector",
                legacyRide != null && !legacyRide.isUnderInspection()
                        && "Track checked".equals(legacyRide.getLastInspectionResult())
                        && inspectorMatches(legacyRide.getLastInspection(), "", ""));
    }


    private static void demonstrateConcurrentOperation() throws InterruptedException {
        System.out.println("\n========== PART 8 | Concurrent operation ==========");

        ThemePark park = new ThemePark();
        Attraction ride = new Ride("R08", "Wind Coaster", 2);
        Attraction show = new Show("S08", "Crystal Dome", 3);
        park.register(ride);
        park.register(show);

        ride.assignOperator(new Staff("0101", "Tom Smith", 32, "Ride operator"));
        show.assignOperator(new Staff("0103", "Jules Park", 34, "Show operator"));

        Visitor quinn = new Visitor("0801", "Quinn", 18, "Perth");

        // One admission already exists when the concurrent session starts.
        ride.joinLine(quinn);
        int beforeSession = ride.runCycle();
        check("One service event is already recorded before the workers start",
                beforeSession == 1 && park.countAllSeats() == 1);

        ride.joinLine(quinn);
        ride.joinLine(new Visitor("0802", "River", 24, "Darwin"));
        ride.joinLine(new Visitor("0803", "Taylor", 40, "Hobart"));

        show.joinLine(quinn);
        show.joinLine(new Visitor("0804", "Morgan", 30, "Sydney"));

        // Each facility attempts three cycles. The park waits for both workers.
        int finalTotal = park.runConcurrently(3);
        park.printSeatCounts();

        int historyTotal = park.countAllSeats();
        System.out.println("[VERIFY] Expected served seats: 6, shared total: "
                + finalTotal + ", history total: " + historyTotal);

        check("The shared count and visit histories both give six service events",
                finalTotal == 6 && historyTotal == 6);
        check("The ride has four service events and the show has two",
                ride.getServedCount() == 4 && show.getServedCount() == 2);
        check("Ride refusals and empty performances are counted correctly",
                ride.getCompletedCycles() == 3
                        && show.getCompletedCycles() == 3
                        && ride.waitingSnapshot().isEmpty()
                        && show.waitingSnapshot().isEmpty());
    }

    /**
     * Compares the saved fields and the order of attractions, queues and histories.
     */
    private static boolean sameParkSnapshot(ThemePark original, ThemePark restored) {
        List<Attraction> expected = original.attractionsSnapshot();
        List<Attraction> actual = restored.attractionsSnapshot();

        if (original == restored || expected.size() != actual.size()) {
            return false;
        }

        for (int i = 0; i < expected.size(); i++) {
            Attraction left = expected.get(i);
            Attraction right = actual.get(i);

            if (left == right
                    || left.getClass() != right.getClass()
                    || !left.getId().equals(right.getId())
                    || !left.getName().equals(right.getName())
                    || left.getBatchCapacity() != right.getBatchCapacity()
                    || left.getCompletedCycles() != right.getCompletedCycles()
                    || !sameOperatorDetails(left.getOperator(), right.getOperator())
                    || !sameVisitorDetails(left.waitingSnapshot(), right.waitingSnapshot())
                    || !sameVisitorDetails(left.historySnapshot(), right.historySnapshot())) {
                return false;
            }

            if (left instanceof Ride) {
                Ride originalRide = (Ride) left;
                Ride restoredRide = (Ride) right;

                if (originalRide.isUnderInspection() != restoredRide.isUnderInspection()
                        || !originalRide.getActiveInspectorId()
                                .equals(restoredRide.getActiveInspectorId())
                        || !originalRide.getActiveInspectorName()
                                .equals(restoredRide.getActiveInspectorName())
                        || !sameInspection(originalRide.getLastInspection(),
                                restoredRide.getLastInspection())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean sameInspection(InspectionRecord expected, InspectionRecord actual) {
        if (expected == null || actual == null) {
            return expected == actual;
        }
        return expected.getResult().equals(actual.getResult())
                && inspectorMatches(actual, expected.getInspectorId(), expected.getInspectorName());
    }


    private static boolean sameOperatorDetails(Staff expected, Staff actual) {
        if (expected == null || actual == null) {
            return expected == actual;
        }

        return expected.getId().equals(actual.getId())
                && expected.getName().equals(actual.getName())
                && expected.getAge() == actual.getAge()
                && expected.getRoleTitle().equals(actual.getRoleTitle())
                && expected.isOnDuty() == actual.isOnDuty();
    }

    private static boolean sameVisitorDetails(List<Visitor> expected, List<Visitor> actual) {
        if (expected.size() != actual.size()) {
            return false;
        }

        // Visitor.equals compares identity only. Recovery must preserve the other fields.
        for (int i = 0; i < expected.size(); i++) {
            Visitor left = expected.get(i);
            Visitor right = actual.get(i);

            if (!left.getId().equals(right.getId())
                    || !left.getName().equals(right.getName())
                    || left.getAge() != right.getAge()
                    || !left.getHomeTown().equals(right.getHomeTown())) {
                return false;
            }
        }

        return true;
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