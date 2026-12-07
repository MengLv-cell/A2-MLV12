/**
 * Stores the inspection state of one ride or facility.
 */
final class InspectionStatus {
    private boolean underInspection;
    private String activeInspectorId;
    private String activeInspectorName;
    private InspectionRecord lastInspection;

    /** Creates an open facility with no recorded inspection. */
    InspectionStatus() {
        this(false, "", "", null);
    }

    /** Restores the current inspection state and the latest completed record. */
    InspectionStatus(boolean underInspection, String activeInspectorId,
                     String activeInspectorName, InspectionRecord lastInspection) {
        InspectionRecord.validateInspector(activeInspectorId, activeInspectorName);
        if (!underInspection && !activeInspectorId.isEmpty()) {
            throw new IllegalArgumentException("An open facility cannot have an active inspector.");
        }

        this.underInspection = underInspection;
        this.activeInspectorId = activeInspectorId;
        this.activeInspectorName = activeInspectorName;
        this.lastInspection = lastInspection;
    }

    /** Closes the facility and captures the details of the employee starting the inspection. */
    boolean begin(String facilityName, Staff inspector) {
        if (inspector != null && !inspector.isOnDuty()) {
            System.out.println("[INSPECTION] Refused: " + inspector.getName() + " is off duty.");
            return false;
        }
        if (underInspection) {
            System.out.println("[INSPECTION] " + facilityName + " is already closed for inspection.");
            return false;
        }

        underInspection = true;
        if (inspector != null) {
            activeInspectorId = inspector.getId();
            activeInspectorName = inspector.getName();
        }

        System.out.println("[INSPECTION] " + facilityName + " is CLOSED for inspection.");
        if (!activeInspectorId.isEmpty()) {
            System.out.println("[INSPECTION] Inspector: " + activeInspectorName);
        }
        return true;
    }

    /** Records the result and reopens the facility. */
    void finish(String facilityName, String result) {
        if (!underInspection) {
            throw new IllegalStateException(facilityName + " has no inspection in progress.");
        }

        lastInspection = new InspectionRecord(activeInspectorId, activeInspectorName, result);
        underInspection = false;
        activeInspectorId = "";
        activeInspectorName = "";
        System.out.println("[INSPECTION] " + facilityName + " is OPEN. Result: "
                + lastInspection.getResult());
    }

    /** Returns whether the facility is closed for inspection. */
    boolean isUnderInspection() {
        return underInspection;
    }

    /** Returns the current inspector ID, or an empty string if unavailable. */
    String getActiveInspectorId() {
        return activeInspectorId;
    }

    /** Returns the current inspector name, or an empty string if unavailable. */
    String getActiveInspectorName() {
        return activeInspectorName;
    }

    /** Returns the latest completed record, or null if none exists. */
    InspectionRecord getLastInspection() {
        return lastInspection;
    }
}