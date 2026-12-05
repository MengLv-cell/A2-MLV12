/**
 * Represents a park employee with a job title and a duty status.
 */
public final class Staff extends Person {
    private final String roleTitle;
    private boolean onDuty;

    /**
     * Creates an employee with an explicitly supplied duty status.
     *
     * @param id digits-only employee ID
     * @param name employee's name
     * @param age employee's age in years
     * @param roleTitle employee's job title
     * @param onDuty whether the employee is currently working
     */
    public Staff(String id, String name, int age, String roleTitle, boolean onDuty) {
        super(id, name, age);
        this.roleTitle = requireText(roleTitle, "Role title");
        this.onDuty = onDuty;
    }

    /** Creates an employee whose shift has started. */
    public Staff(String id, String name, int age, String roleTitle) {
        this(id, name, age, roleTitle, true);
    }

    /** Returns the employee's job title. */
    public String getRoleTitle() {
        return roleTitle;
    }

    /** Returns whether the employee is currently working. */
    public boolean isOnDuty() {
        return onDuty;
    }

    /** Updates the employee's duty status and reports the change. */
    public void setOnDuty(boolean onDuty) {
        this.onDuty = onDuty;
        System.out.println("[STAFF] " + getName() + " on duty: " + this.onDuty);
    }

    /** Displays the inherited details, job title and duty status. */
    @Override
    public String toString() {
        return "Staff[" + super.toString()
                + ", role=" + roleTitle + ", onDuty=" + onDuty + "]";
    }
}