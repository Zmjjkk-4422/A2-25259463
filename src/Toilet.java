/**
 * A toilet facility in the park.
 *
 * <p>A toilet is <em>not</em> an attraction: it has no waiting line, no
 * audience and no cycles. It does, however, need periodic safety inspection,
 * so it implements {@link Inspectable} using the same inspection contract as
 * a ride. This shows the interface being shared by two otherwise unrelated
 * types.</p>
 */
public class Toilet implements Inspectable {

    /** Numeric-only identifier of the facility. */
    private final String id;

    /** Display name / location label of the toilet. */
    private final String name;

    /** Whether the toilet is currently closed for inspection. */
    private boolean closedForInspection;

    /** Outcome of the latest inspection, or {@code null} if none recorded. */
    private String inspectionResult;

    /**
     * Creates a toilet facility.
     *
     * @param id   numeric-only identifier
     * @param name location / name label; must not be blank
     */
    public Toilet(String id, String name) {
        if (id == null || !isAlphanumeric(id)) {
            throw new IllegalArgumentException("Facility ID must contain letters or digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility name must not be blank.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.closedForInspection = false;
        this.inspectionResult = null;
    }

    /**
     * Checks whether a text contains only letters and digits.
     *
     * @param text the text to check
     * @return {@code true} if every character is a letter or digit and the text is not empty
     */
    private static boolean isAlphanumeric(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isLetterOrDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the facility ID.
     *
     * @return numeric-only ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the facility name.
     *
     * @return location / name label
     */
    public String getName() {
        return name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void closeForInspection() {
        this.closedForInspection = true;
        System.out.println("INSPECTION: " + name + " is now CLOSED for inspection.");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void reopenAfterInspection() {
        this.closedForInspection = false;
        System.out.println("INSPECTION: " + name + " has reopened after inspection.");
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} if the toilet is closed for inspection
     */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * {@inheritDoc}
     *
     * @param result inspection outcome to record
     */
    @Override
    public void recordInspectionResult(String result) {
        this.inspectionResult = result;
    }

    /**
     * {@inheritDoc}
     *
     * @return recorded inspection result
     */
    @Override
    public String getInspectionResult() {
        return inspectionResult;
    }

    /**
     * {@inheritDoc}
     *
     * @return toilet details plus inspection status
     */
    @Override
    public String toString() {
        return "Facility ID: " + id
                + " | Name: " + name
                + " | Closed for inspection: " + (closedForInspection ? "Yes" : "No")
                + " | Last inspection: " + (inspectionResult == null ? "n/a" : inspectionResult);
    }
}

