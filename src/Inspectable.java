/**
 * Defines the inspection operations shared by rides and park facilities.
 */
public interface Inspectable {
    /**
     * Closes the object and starts an inspection.
     *
     * @return true if the inspection started, or false if one is already underway
     */
    boolean beginInspection();

    /**
     * Records the result, ends the inspection and reopens the object.
     *
     * @param result non-blank description of the inspection outcome
     */
    void finishInspection(String result);

    /** Returns whether the object is currently closed for inspection. */
    boolean isUnderInspection();

    /** Returns the most recent result, or an empty string before the first inspection. */
    String getLastInspectionResult();
}


