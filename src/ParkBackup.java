import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Backs a park up to a text file and restores it on restart.
 *
 * <p>One record is stored per line, with comma-separated values. Three record
 * types are used:</p>
 * <ul>
 *     <li>{@code ATTR} - an attraction, its operator and its cycle count;</li>
 *     <li>{@code QUEUE} - a visitor still waiting at an attraction;</li>
 *     <li>{@code HIST} - a visitor already served by an attraction.</li>
 * </ul>
 *
 * <p>Storage is not perfectly reliable: a file may be missing, unreadable or
 * contain a malformed line. Every I/O failure is caught and reported clearly,
 * a single bad line is skipped without losing the rest of the park, and all
 * file resources are closed automatically with try-with-resources.</p>
 */
public class ParkBackup {

    /** Delimiter separating values inside one record. */
    private static final String DELIMITER = ",";

    /**
     * Writes the park's attractions, operators, waiting lines and histories
     * to a text file.
     *
     * @param park     the park to back up
     * @param filePath destination file path
     * @return a log message describing success or failure
     */
    public String saveToFile(Park park, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Attraction attraction : park.getAttractions()) {
                Staff operator = attraction.getOperator();
                String opId = operator == null ? "" : operator.getId();
                String opName = operator == null ? "" : operator.getName();
                String opAge = operator == null ? "" : String.valueOf(operator.getAge());
                String opRole = operator == null ? "" : operator.getRole();
                String extra = attraction instanceof Show
                        ? ((Show) attraction).getGenre() : "";

                writer.write("ATTR" + DELIMITER
                        + attraction.getKind().toUpperCase() + DELIMITER
                        + attraction.getId() + DELIMITER
                        + attraction.getName() + DELIMITER
                        + attraction.getCapacityPerCycle() + DELIMITER
                        + attraction.getCyclesRun() + DELIMITER
                        + opId + DELIMITER + opName + DELIMITER + opAge + DELIMITER + opRole
                        + DELIMITER + extra);
                writer.newLine();

                for (Visitor visitor : attraction.getWaitingLine()) {
                    writeVisitorRecord(writer, "QUEUE", attraction.getId(), visitor);
                }
                for (Visitor visitor : attraction.getServedHistory()) {
                    writeVisitorRecord(writer, "HIST", attraction.getId(), visitor);
                }
            }
            return "SUCCESS: Park backed up to \"" + filePath + "\".";
        } catch (IOException e) {
            return "FAILURE: Could not write backup to \"" + filePath + "\": " + e.getMessage();
        }
    }

    /**
     * Writes one QUEUE or HIST record for a visitor.
     *
     * @param writer     active writer
     * @param recordType {@code QUEUE} or {@code HIST}
     * @param attractionId attraction the visitor belongs to
     * @param visitor    the visitor to record
     * @throws IOException if the write fails
     */
    private void writeVisitorRecord(BufferedWriter writer, String recordType,
                                    String attractionId, Visitor visitor) throws IOException {
        writer.write(recordType + DELIMITER
                + attractionId + DELIMITER
                + visitor.getId() + DELIMITER
                + visitor.getName() + DELIMITER
                + visitor.getAge() + DELIMITER
                + visitor.getTicketType());
        writer.newLine();
    }

    /**
     * Loads a park back from a backup file. A missing or unreadable file, or a
     * malformed line, is reported and skipped rather than crashing the program.
     *
     * @param filePath source backup file path
     * @return the restored park (empty if the file could not be read)
     */
    public Park loadFromFile(String filePath) {
        Park park = new Park();
        Map<String, Attraction> attractionById = new HashMap<>();
        Map<String, Staff> staffById = new HashMap<>();
        Map<String, Visitor> visitorById = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    restoreLine(line, park, attractionById, staffById, visitorById);
                } catch (Exception e) {
                    System.out.println("WARNING: Skipping malformed line " + lineNumber
                            + " in \"" + filePath + "\": " + e.getMessage());
                }
            }
            System.out.println("SUCCESS: Park restored from \"" + filePath + "\".");
        } catch (IOException e) {
            System.out.println("FAILURE: Could not read backup \"" + filePath + "\": " + e.getMessage());
        }
        return park;
    }

    /**
     * Parses and restores one record line.
     *
     * @param line          one backup record
     * @param park          park being restored
     * @param attractionById cache of restored attractions
     * @param staffById     cache of restored staff
     * @param visitorById   cache of restored visitors
     */
    private void restoreLine(String line, Park park, Map<String, Attraction> attractionById,
                             Map<String, Staff> staffById, Map<String, Visitor> visitorById) {
        String[] parts = line.split(DELIMITER, -1);
        String recordType = parts[0];

        if ("ATTR".equals(recordType)) {
            restoreAttraction(parts, park, attractionById, staffById);
        } else if ("QUEUE".equals(recordType)) {
            restoreVisitor(parts, attractionById, visitorById, true);
        } else if ("HIST".equals(recordType)) {
            restoreVisitor(parts, attractionById, visitorById, false);
        } else {
            throw new IllegalArgumentException("unknown record type \"" + recordType + "\"");
        }
    }

    /**
     * Restores an ATTR record, including its operator and cycle count.
     *
     * @param parts      split record fields
     * @param park       park being restored
     * @param attractionById attraction cache
     * @param staffById  staff cache
     */
    private void restoreAttraction(String[] parts, Park park,
                                   Map<String, Attraction> attractionById,
                                   Map<String, Staff> staffById) {
        if (parts.length < 11) {
            throw new IllegalArgumentException("ATTR record needs 11 fields, found " + parts.length);
        }
        String kind = parts[1];
        String id = parts[2];
        String name = parts[3];
        int capacity = Integer.parseInt(parts[4]);
        int cycles = Integer.parseInt(parts[5]);
        String opId = parts[6];
        String opName = parts[7];
        int opAge = parts[8].trim().isEmpty() ? 0 : Integer.parseInt(parts[8]);
        String opRole = parts[9];
        String extra = parts[10];

        Attraction attraction;
        if ("RIDE".equals(kind)) {
            attraction = new Ride(id, name, capacity);
        } else if ("SHOW".equals(kind)) {
            attraction = new Show(id, name, capacity, extra);
        } else {
            throw new IllegalArgumentException("unknown attraction kind \"" + kind + "\"");
        }
        attraction.restoreCyclesRun(cycles);

        if (!opId.trim().isEmpty()) {
            Staff operator = staffById.get(opId);
            if (operator == null) {
                operator = new Staff(opId, opName, opAge, opRole);
                staffById.put(opId, operator);
            }
            attraction.assignOperator(operator);
        }

        park.registerAttraction(attraction);
        attractionById.put(id, attraction);
    }

    /**
     * Restores a QUEUE or HIST visitor record.
     *
     * @param parts          split record fields
     * @param attractionById attraction cache
     * @param visitorById    visitor cache
     * @param toQueue        {@code true} to place in the queue, {@code false} to history
     */
    private void restoreVisitor(String[] parts, Map<String, Attraction> attractionById,
                                Map<String, Visitor> visitorById, boolean toQueue) {
        if (parts.length < 6) {
            throw new IllegalArgumentException("visitor record needs 6 fields, found " + parts.length);
        }
        String attractionId = parts[1];
        String visitorId = parts[2];
        String visitorName = parts[3];
        int visitorAge = Integer.parseInt(parts[4]);
        String ticket = parts[5];

        Attraction attraction = attractionById.get(attractionId);
        if (attraction == null) {
            throw new IllegalArgumentException("no attraction with ID " + attractionId);
        }
        Visitor visitor = visitorById.get(visitorId);
        if (visitor == null) {
            visitor = new Visitor(visitorId, visitorName, visitorAge, ticket);
            visitorById.put(visitorId, visitor);
        }

        if (toQueue) {
            attraction.addToQueue(visitor);
        } else {
            attraction.recordServed(visitor);
        }
    }
}

