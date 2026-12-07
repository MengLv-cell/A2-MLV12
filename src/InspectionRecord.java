/** Stores the inspection outcome and the inspector's details as they were when the inspection began. */
public final class InspectionRecord {
    private final String inspectorId;
    private final String inspectorName;
    private final String result;

    /** Creates a completed record. Empty ID and name indicate that the inspector is unknown. */
    InspectionRecord(String inspectorId, String inspectorName, String result) {
        validateInspector(inspectorId, inspectorName);
        this.inspectorId = inspectorId;
        this.inspectorName = inspectorName;
        this.result = Person.requireText(result, "Inspection result");
    }

    /** Returns the inspector ID, or an empty string when unknown. */
    public String getInspectorId() {
        return inspectorId;
    }

    /** Returns the inspector's name at inspection time, or an empty string when unknown. */
    public String getInspectorName() {
        return inspectorName;
    }

    /** Returns the completed inspection outcome. */
    public String getResult() {
        return result;
    }

    static void validateInspector(String id, String name) {
        if (id.isEmpty() && name.isEmpty()) {
            return;
        }
        if (!id.matches("[0-9]+") || name.isBlank()) {
            throw new IllegalArgumentException("Inspector requires a digits-only ID and a name.");
        }
    }
}