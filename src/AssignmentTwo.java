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