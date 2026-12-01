/**
 * A ride attraction, such as a roller coaster or a merry-go-round.
 *
 * <p>A ride extends {@link Attraction} and implements {@link Inspectable}
 * because rides must be inspected for technical safety. A ride only runs when
 * there is someone to serve; it does nothing when its line is empty. While an
 * inspection is underway the ride is closed and cannot run a cycle.</p>
 */
public class Ride extends Attraction implements Inspectable {

    /** Whether the ride is currently closed for an inspection. */
    private boolean closedForInspection;

    /** Outcome of the latest inspection, or {@code null} if none recorded. */
    private String inspectionResult;

    /**
     * Creates a ride with its core details.
     *
     * @param id               numeric-only identifier
     * @param name             display name
     * @param capacityPerCycle maximum riders per cycle
     */
    public Ride(String id, String name, int capacityPerCycle) {
        super(id, name, capacityPerCycle);
        this.closedForInspection = false;
        this.inspectionResult = null;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code false}: a ride does not run to an empty house
     */
    @Override
    protected boolean runsToEmptyHouse() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} if the ride is closed for inspection
     */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void closeForInspection() {
        this.closedForInspection = true;
        System.out.println("INSPECTION: " + getName() + " is now CLOSED for inspection.");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void reopenAfterInspection() {
        this.closedForInspection = false;
        System.out.println("INSPECTION: " + getName() + " has reopened after inspection.");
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
     * @return the label "Ride"
     */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * {@inheritDoc}
     *
     * @return ride details plus inspection status
     */
    @Override
    public String toString() {
        return commonDetails()
                + " | Closed for inspection: " + (closedForInspection ? "Yes" : "No")
                + " | Last inspection: " + (inspectionResult == null ? "n/a" : inspectionResult);
    }
}

