/**
 * A contract for anything in the park that a member of staff can inspect for
 * safety.
 *
 * <p>A ride and a toilet both need inspection, even though they share no
 * common ancestor: a ride is an attraction, a toilet is a facility. Java
 * interfaces provide a reusable contract for otherwise unrelated types. Any
 * class that implements this interface must be able to close while an
 * inspection is underway, reopen afterwards, and record the inspection
 * outcome. Nothing specific to running an attraction belongs here, so a
 * toilet can honour the same contract as a ride.</p>
 */
public interface Inspectable {

    /**
     * Closes this item so it cannot be used while an inspection is underway.
     */
    void closeForInspection();

    /**
     * Reopens this item after the inspection has finished.
     */
    void reopenAfterInspection();

    /**
     * Reports whether this item is currently closed for inspection.
     *
     * @return {@code true} if the item is closed during an inspection
     */
    boolean isClosedForInspection();

    /**
     * Records the outcome of the latest inspection.
     *
     * @param result a short description of the inspection outcome
     */
    void recordInspectionResult(String result);

    /**
     * Returns the recorded outcome of the latest inspection.
     *
     * @return inspection result, or {@code null} if none has been recorded
     */
    String getInspectionResult();
}

