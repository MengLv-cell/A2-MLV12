/**
 * Stores the identity and basic details shared by staff and visitors.
 */
public abstract class Person {
    private final String id;
    private String name;
    private int age;

    /**
     * Creates a person with a valid ID, name and age.
     *
     * @param id digits-only identifier
     * @param name person's name
     * @param age person's age in years
     * @throws IllegalArgumentException if any detail is invalid
     */
    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new IllegalArgumentException("ID must contain digits only.");
        }
        this.id = id;
        this.name = requireText(name, "Name");
        this.age = requireAge(age);
    }

    /** Returns the ID, including any leading zeroes. */
    public String getId() {
        return id;
    }

    /** Returns the person's name. */
    public String getName() {
        return name;
    }

    /** Returns the person's age in years. */
    public int getAge() {
        return age;
    }

    /** Updates the name after checking that it contains visible characters. */
    public void setName(String name) {
        this.name = requireText(name, "Name");
    }

    /** Updates the age after checking that it is between 0 and 130. */
    public void setAge(int age) {
        this.age = requireAge(age);
    }

    private static int requireAge(int age) {
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        return age;
    }

    /** Checks that a required text value contains visible characters. */
    protected static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value.strip();
    }

    /** Returns the details shared by staff and visitors. */
    @Override
    public String toString() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }
}