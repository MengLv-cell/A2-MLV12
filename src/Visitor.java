/**
 * Represents a park visitor with a hometown and a stable ID.
 */
public final class Visitor extends Person implements Comparable<Visitor> {
    private String homeTown;

    /**
     * Creates a visitor with validated personal details and a hometown.
     *
     * @param id digits-only visitor ID
     * @param name visitor's name
     * @param age visitor's age in years
     * @param homeTown visitor's hometown
     */
    public Visitor(String id, String name, int age, String homeTown) {
        super(id, name, age);
        this.homeTown = requireText(homeTown, "Hometown");
    }

    /** Returns the visitor's hometown. */
    public String getHomeTown() {
        return homeTown;
    }

    /** Updates the hometown after checking that it is not blank. */
    public void setHomeTown(String homeTown) {
        this.homeTown = requireText(homeTown, "Hometown");
    }

    /** Sorts visitors by age, using ID to break ties. */
    @Override
    public int compareTo(Visitor other) {
        int ageOrder = Integer.compare(getAge(), other.getAge());
        if (ageOrder != 0) {
            return ageOrder;
        }
        return getId().compareTo(other.getId());
    }

    /** Checks whether two objects represent the same visitor ID. */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return getId().equals(visitor.getId());
    }

    /** Uses the same ID as equals so hash-based collections can deduplicate visitors. */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /** Displays the inherited details followed by the hometown. */
    @Override
    public String toString() {
        return "Visitor[" + super.toString() + ", hometown=" + homeTown + "]";
    }
}