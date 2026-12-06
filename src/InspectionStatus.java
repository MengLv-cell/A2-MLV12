/**
 * Stores the inspection state of one ride or facility.
 */
final class InspectionStatus {
    private boolean underInspection;
    private String lastResult;

    /** Creates an open facility with no recorded inspection. */
    InspectionStatus() {
        this("");
    }

    /**
     * Creates an open facility with its last inspection result restored.
     *
     * @param lastResult recorded result, or an empty string if never inspected
     */
    InspectionStatus(String lastResult) {
        if (lastResult == null || (!lastResult.isEmpty() && lastResult.isBlank())) {
            throw new IllegalArgumentException("Invalid last inspection result.");
        }
        this.lastResult = lastResult.strip();
    }

    /**
     * Closes the facility for inspection.
     *
     * @return true if the inspection started, or false if one was already underway
     */
    boolean begin(String facilityName) {
        if (underInspection) {
            System.out.println("[INSPECTION] " + facilityName + " is already closed for inspection.");
            return false;
        }

        underInspection = true;
        System.out.println("[INSPECTION] " + facilityName + " is CLOSED for inspection.");
        return true;
    }

    /** Records the result and reopens the facility. */
    void finish(String facilityName, String result) {
        if (!underInspection) {
            throw new IllegalStateException(facilityName + " has no inspection in progress.");
        }
        if (result == null || result.isBlank()) {
            throw new IllegalArgumentException("Inspection result must not be blank.");
        }

        lastResult = result.strip();
        underInspection = false;
        System.out.println("[INSPECTION] " + facilityName + " is OPEN. Result: " + lastResult);
    }

    /** Returns whether the facility is closed for inspection. */
    boolean isUnderInspection() {
        return underInspection;
    }

    /** Returns the result, or an empty string before the first inspection. */
    String getLastResult() {
        return lastResult;
    }
}