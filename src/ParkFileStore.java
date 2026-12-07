import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves a park snapshot to a UTF-8 text file and restores it into a new park.
 */
public final class ParkFileStore {
    private static final String LEGACY_HEADER = "THEME_PARK_V1";
    private static final String HEADER = "THEME_PARK_V2";

    /**
     * Saves a V2 park snapshot between operating cycles.
     * A ride can be saved while it is closed for inspection.
     * @param park park whose attractions will be saved
     * @param file backup destination in an existing directory
     * @return true if the backup was written successfully
     */
    public boolean save(ThemePark park, Path file) {
        Path destination = file.toAbsolutePath();
        Path stagingFile = null;

        try {
            List<String> rows = snapshotRows(park);
            stagingFile = Files.createTempFile(destination.getParent(), "park-", ".tmp");

            try (BufferedWriter writer = Files.newBufferedWriter(
                    stagingFile, StandardCharsets.UTF_8)) {
                for (String row : rows) {
                    writer.write(row);
                    writer.newLine();
                }
            }

            Files.move(stagingFile, destination, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("[SAVE] Wrote " + (rows.size() - 1)
                    + " records to " + file.getFileName() + ".");
            return true;
        } catch (IOException | IllegalArgumentException exception) {
            System.out.println("[SAVE] Failed: " + exception.getMessage());
            return false;
        } finally {
            if (stagingFile != null) {
                try {
                    Files.deleteIfExists(stagingFile);
                } catch (IOException exception) {
                    System.out.println("[SAVE] Could not remove temporary file: "
                            + exception.getMessage());
                }
            }
        }
    }

    /**
     * Loads a V1 or V2 snapshot and reports malformed records.
     * @param file backup file to read
     * @return a new park containing the successfully restored records
     */
    public ThemePark load(Path file) {
        ThemePark restored = new ThemePark();
        int accepted = 0;
        int skipped = 0;

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            boolean legacy = LEGACY_HEADER.equals(header);
            if (!legacy && !HEADER.equals(header)) {
                System.out.println("[LOAD] Invalid or missing backup header: " + file);
                return restored;
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    restoreRecord(restored, line.split("\t", -1), legacy);
                    accepted++;
                } catch (IllegalArgumentException exception) {
                    skipped++;
                    System.out.println("[LOAD] Skipped line " + lineNumber
                            + ": " + exception.getMessage());
                }
            }

            System.out.println("[LOAD] " + file.getFileName() + ": restored "
                    + accepted + " records, skipped " + skipped + ".");
        } catch (NoSuchFileException exception) {
            System.out.println("[LOAD] Missing backup: " + file);
        } catch (IOException exception) {
            System.out.println("[LOAD] Could not finish reading " + file
                    + ": " + exception.getMessage()
                    + " (records restored: " + accepted + ")");
        }

        return restored;
    }

    private List<String> snapshotRows(ThemePark park) {
        List<String> rows = new ArrayList<>();
        rows.add(HEADER);

        for (Attraction attraction : park.attractionsSnapshot()) {
            rows.add(attractionRow(attraction));

            for (Visitor visitor : attraction.waitingSnapshot()) {
                rows.add(visitorRow("QUEUE", attraction, visitor));
            }
            for (Visitor visitor : attraction.historySnapshot()) {
                rows.add(visitorRow("HISTORY", attraction, visitor));
            }
        }
        return rows;
    }

    private String attractionRow(Attraction attraction) {
        String type;
        String lastInspection = "";
        String inspectionFields = row("false", "", "", "", "");

        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            type = "RIDE";
            InspectionRecord record = ride.getLastInspection();
            String lastInspectorId = "";
            String lastInspectorName = "";
            if (record != null) {
                lastInspection = record.getResult();
                lastInspectorId = record.getInspectorId();
                lastInspectorName = record.getInspectorName();
            }
            inspectionFields = row(Boolean.toString(ride.isUnderInspection()),
                    ride.getActiveInspectorId(), ride.getActiveInspectorName(),
                    lastInspectorId, lastInspectorName);
        } else if (attraction instanceof Show) {
            type = "SHOW";
        } else {
            throw new IllegalArgumentException(
                    "Unsupported attraction type: " + attraction.getClass().getSimpleName());
        }

        String base = row(type, attraction.getId(), attraction.getName(),
                Integer.toString(attraction.getBatchCapacity()),
                Integer.toString(attraction.getCompletedCycles()), lastInspection);

        return base + "\t" + operatorFields(attraction.getOperator()) + "\t" + inspectionFields;
    }

    private String operatorFields(Staff operator) {
        if (operator == null) {
            return row("", "", "", "", "");
        }

        return row(operator.getId(), operator.getName(),
                Integer.toString(operator.getAge()), operator.getRoleTitle(),
                Boolean.toString(operator.isOnDuty()));
    }

    private String visitorRow(String type, Attraction attraction, Visitor visitor) {
        return row(type, attraction.getId(), visitor.getId(), visitor.getName(),
                Integer.toString(visitor.getAge()), visitor.getHomeTown());
    }

    private String row(String... fields) {
        for (String field : fields) {
            if (field.contains("\t") || field.contains("\r") || field.contains("\n")) {
                throw new IllegalArgumentException(
                        "Tabs and line breaks are reserved by the backup format.");
            }
        }
        return String.join("\t", fields);
    }

    private void restoreRecord(ThemePark park, String[] fields, boolean legacy) {
        switch (fields[0]) {
            case "RIDE":
            case "SHOW":
                restoreAttraction(park, fields, legacy);
                break;
            case "QUEUE":
            case "HISTORY":
                restoreVisitor(park, fields);
                break;
            default:
                throw new IllegalArgumentException("Unknown record type: " + fields[0]);
        }
    }

    private void restoreAttraction(ThemePark park, String[] fields, boolean legacy) {
        expectLength(fields, legacy ? 11 : 16);
        int capacity = Integer.parseInt(fields[3]);
        int completedCycles = Integer.parseInt(fields[4]);

        Attraction attraction;
        if (fields[0].equals("RIDE")) {
            attraction = new Ride(fields[1], fields[2], capacity, completedCycles,
                    restoreInspection(fields, legacy));
        } else {
            if (!fields[5].isEmpty()) {
                throw new IllegalArgumentException("A show cannot have an inspection result.");
            }
            if (!legacy && (!"false".equals(fields[11]) || !fields[12].isEmpty()
                    || !fields[13].isEmpty() || !fields[14].isEmpty() || !fields[15].isEmpty())) {
                throw new IllegalArgumentException("A show cannot have an inspection state.");
            }
            attraction = new Show(fields[1], fields[2], capacity, completedCycles);
        }

        Staff operator = restoreOperator(fields);
        if (!park.register(attraction)) {
            throw new IllegalArgumentException("Duplicate attraction ID: " + attraction.getId());
        }
        if (operator != null) {
            attraction.assignOperator(operator);
        }
    }

    private InspectionStatus restoreInspection(String[] fields, boolean legacy) {
        String lastResult = fields[5];
        if (legacy) {
            InspectionRecord record = lastResult.isEmpty()
                    ? null : new InspectionRecord("", "", lastResult);
            return new InspectionStatus(false, "", "", record);
        }

        if (!"true".equals(fields[11]) && !"false".equals(fields[11])) {
            throw new IllegalArgumentException("Inspection status must be true or false.");
        }

        InspectionRecord record = null;
        if (!lastResult.isEmpty()) {
            record = new InspectionRecord(fields[14], fields[15], lastResult);
        } else if (!fields[14].isEmpty() || !fields[15].isEmpty()) {
            throw new IllegalArgumentException("Inspector details have no completed outcome.");
        }

        return new InspectionStatus(Boolean.parseBoolean(fields[11]), fields[12], fields[13],
                record);
    }

    private Staff restoreOperator(String[] fields) {
        if (fields[6].isEmpty()) {
            for (int i = 7; i <= 10; i++) {
                if (!fields[i].isEmpty()) {
                    throw new IllegalArgumentException("Operator details have no ID.");
                }
            }
            return null;
        }

        if (!fields[10].equals("true") && !fields[10].equals("false")) {
            throw new IllegalArgumentException("Duty status must be true or false.");
        }

        return new Staff(fields[6], fields[7], Integer.parseInt(fields[8]),
                fields[9], Boolean.parseBoolean(fields[10]));
    }

    private void restoreVisitor(ThemePark park, String[] fields) {
        expectLength(fields, 6);
        Visitor visitor = new Visitor(fields[2], fields[3],
                Integer.parseInt(fields[4]), fields[5]);
        Attraction attraction = park.findAttraction(fields[1]);

        if (attraction == null) {
            throw new IllegalArgumentException("Unknown attraction ID: " + fields[1]);
        }
        if (fields[0].equals("QUEUE")) {
            attraction.joinLine(visitor);
        } else {
            attraction.recordVisit(visitor);
        }
    }

    private void expectLength(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("Expected " + expected
                    + " fields, found " + fields.length + ".");
        }
    }
}