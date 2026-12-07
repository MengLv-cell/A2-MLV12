/**
 * Defines the inspection operations shared by rides and park facilities.
 */
public interface Inspectable {
    /**
     * Closes the object and starts an inspection.
     *
     * @return true if the inspection started, or false if one is already underway
     */
    default boolean beginInspection() {
        return beginInspection(null);
    }

    /** Closes the facility for an on-duty employee, or without an identified employee if null is supplied. Returns false if an inspection is already in progress or the employee is off duty. */
    boolean beginInspection(Staff inspector);

    /**
     * Records the result, ends the inspection and reopens the object.
     *
     * @param result non-blank description of the inspection outcome
     */
    void finishInspection(String result);

    /** Returns whether the object is currently closed for inspection. */
    boolean isUnderInspection();

    /** Returns the most recent result, or an empty string before the first inspection. */
    default String getLastInspectionResult() {
        InspectionRecord record = getLastInspection();
        return record == null ? "" : record.getResult();
    }

    /** Returns the latest completed inspection record, or null if none exists. */
    InspectionRecord getLastInspection();
}