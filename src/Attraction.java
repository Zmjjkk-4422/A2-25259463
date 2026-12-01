import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * Shared base class for every attraction in the park.
 *
 * <p>All attractions share the same core machinery: a numeric ID, a name, a
 * waiting line, a record of visitors already served, an operator, the maximum
 * number of visitors served per cycle, and a count of how many cycles have
 * run. This shared state and behaviour is written once here so that concrete
 * attractions ({@link Ride} and {@link Show}) can reuse it without
 * duplication.</p>
 *
 * <p>The class is declared {@code abstract} so that a plain, generic
 * attraction cannot be created directly. The only difference between the two
 * kinds is the rule for whether a cycle may run: a ride runs only when
 * someone is waiting, while a show goes ahead even to an empty house. Each
 * subclass supplies that rule through {@link #runsToEmptyHouse()}.</p>
 */
public abstract class Attraction {

    /** Numeric-only identifier of the attraction, used to look it up in the park. */
    private final String id;

    /** Display name of the attraction, for example "Thunder Coaster". */
    private final String name;

    /** Maximum number of visitors served in one cycle. */
    private final int capacityPerCycle;

    /** Staff member operating this attraction; {@code null} when unassigned. */
    private Staff operator;

    /** Visitors currently waiting, kept in strict arrival order (FIFO). */
    private final Queue<Visitor> waitingLine = new ArrayDeque<>();

    /** Visitors already served; the same visitor may appear more than once. */
    private final List<Visitor> servedHistory = new ArrayList<>();

    /** Number of cycles run so far during the day. */
    private int cyclesRun;

    /**
     * Creates an attraction with its shared core details.
     *
     * @param id               numeric-only identifier; digits only
     * @param name             display name; must not be blank
     * @param capacityPerCycle maximum visitors served per cycle; must be positive
     * @throws IllegalArgumentException if any detail is invalid
     */
    public Attraction(String id, String name, int capacityPerCycle) {
        if (id == null || !isAlphanumeric(id)) {
            throw new IllegalArgumentException("Attraction ID must contain letters or digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (capacityPerCycle <= 0) {
            throw new IllegalArgumentException("Capacity per cycle must be positive.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.capacityPerCycle = capacityPerCycle;
        this.cyclesRun = 0;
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

    // ------------------------------------------------------------------
    // Operator management
    // ------------------------------------------------------------------

    /**
     * Assigns the staff member who operates this attraction.
     *
     * @param staff the operator to assign; must not be {@code null}
     * @return a log message describing the assignment
     */
    public String assignOperator(Staff staff) {
        if (staff == null) {
            return "WARNING: " + name + " - operator not assigned: staff member is missing.";
        }
        this.operator = staff;
        return "SUCCESS: " + staff.getName() + " (" + staff.getRole() + ") is now operating " + name + ".";
    }

    /**
     * Removes the current operator, leaving the attraction unstaffed.
     *
     * @return a log message describing the removal
     */
    public String removeOperator() {
        if (operator == null) {
            return "WARNING: " + name + " has no operator to remove.";
        }
        String removed = operator.getName();
        this.operator = null;
        return "SUCCESS: " + removed + " has been removed from operating " + name + ".";
    }

    // ------------------------------------------------------------------
    // Waiting line (Part 3)
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor joining the line; must not be {@code null}
     * @return a log message describing the outcome
     */
    public String addToQueue(Visitor visitor) {
        if (visitor == null) {
            return "WARNING: " + name + " - visitor not added: visitor is missing.";
        }
        waitingLine.offer(visitor);
        return "SUCCESS: " + visitor.getName() + " joined the queue for " + name
                + " (" + waitingLine.size() + " waiting).";
    }

    /**
     * Removes and returns the visitor at the front of the line, who should be
     * served next.
     *
     * @return the next visitor, or {@code null} if the line is empty
     */
    public Visitor removeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("WARNING: " + name + " - queue is empty, no visitor to serve next.");
            return null;
        }
        System.out.println("SUCCESS: " + next.getName() + " is next to be served for " + name + ".");
        return next;
    }

    /** Prints all waiting visitors in the order they joined the line. */
    public void displayWaitingLine() {
        System.out.println("Waiting line for " + name + " (" + waitingLine.size() + " waiting):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("  " + position + ". " + visitor);
            position++;
        }
    }

    // ------------------------------------------------------------------
    // Visit history (Part 4)
    // ------------------------------------------------------------------

    /**
     * Records that a visitor has been served by this attraction.
     *
     * @param visitor the served visitor; must not be {@code null}
     */
    public void recordServed(Visitor visitor) {
        if (visitor != null) {
            servedHistory.add(visitor);
        }
    }

    /**
     * Checks whether a visitor already appears in the served history.
     *
     * @param visitor the visitor to look for
     * @return {@code true} if the visitor is already in the history
     */
    public boolean hasServed(Visitor visitor) {
        return visitor != null && servedHistory.contains(visitor);
    }

    /**
     * Returns how many visitors have been served (repeat visits counted).
     *
     * @return number of served entries in the history
     */
    public int servedCount() {
        return servedHistory.size();
    }

    /** Prints the served history in the order visitors were served. */
    public void displayHistory() {
        System.out.println("Served history for " + name + " (" + servedHistory.size() + " served):");
        printHistory(servedHistory);
    }

    /** Prints the served history ordered by visitor age. */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        Collections.sort(sorted);
        System.out.println("Served history for " + name + " ordered by age:");
        printHistory(sorted);
    }

    /** Prints the served history ordered by name, then ticket type. */
    public void displayHistoryByNameThenTicket() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        sorted.sort(new NameThenTicketComparator());
        System.out.println("Served history for " + name + " ordered by name then ticket:");
        printHistory(sorted);
    }

    /**
     * Prints each visitor in a history list, or a note if it is empty.
     *
     * @param history the visitors to print
     */
    private void printHistory(List<Visitor> history) {
        if (history.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        for (Visitor visitor : history) {
            System.out.println("  - " + visitor);
        }
    }

    // ------------------------------------------------------------------
    // Operating a cycle (Part 5)
    // ------------------------------------------------------------------

    /**
     * Runs one cycle using the template-method pattern. The shared checks and
     * serving steps live here; each subclass only supplies its own rule for
     * whether an empty queue may still run.
     *
     * @return a log message describing what happened, including any refusal reason
     */
    public final String runCycle() {
        if (operator == null) {
            return "REFUSED: " + name + " cannot run - no operator is assigned.";
        }
        if (isClosedForInspection()) {
            return "REFUSED: " + name + " cannot run - it is closed for inspection.";
        }
        if (!runsToEmptyHouse() && waitingLine.isEmpty()) {
            return "REFUSED: " + name + " cannot run - the waiting line is empty.";
        }

        int batch = Math.min(capacityPerCycle, waitingLine.size());
        List<Visitor> servedThisCycle = new ArrayList<>();
        for (int i = 0; i < batch; i++) {
            Visitor visitor = waitingLine.poll();
            servedHistory.add(visitor);
            servedThisCycle.add(visitor);
        }
        cyclesRun++;

        if (servedThisCycle.isEmpty()) {
            return "CYCLE " + cyclesRun + ": " + name + " ran an empty performance for no waiting visitors.";
        }
        StringBuilder names = new StringBuilder();
        for (Visitor visitor : servedThisCycle) {
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(visitor.getName());
        }
        return "CYCLE " + cyclesRun + ": " + name + " served " + servedThisCycle.size()
                + " visitor(s): " + names + ".";
    }

    /**
     * Reports whether this attraction may run a cycle when the queue is empty.
     * A ride returns {@code false}; a show returns {@code true}.
     *
     * @return {@code true} if the attraction runs even to an empty house
     */
    protected abstract boolean runsToEmptyHouse();

    /**
     * Reports whether this attraction is currently closed for inspection.
     * The default is not closed; a ride overrides this with its inspection state.
     *
     * @return {@code true} if closed for inspection
     */
    protected boolean isClosedForInspection() {
        return false;
    }

    /**
     * Returns the kind label of this attraction, for example "Ride" or "Show".
     *
     * @return attraction kind
     */
    public abstract String getKind();

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    /**
     * Returns the attraction ID.
     *
     * @return numeric-only ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the attraction name.
     *
     * @return display name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the maximum visitors served per cycle.
     *
     * @return capacity per cycle
     */
    public int getCapacityPerCycle() {
        return capacityPerCycle;
    }

    /**
     * Returns the current operator, or {@code null} if unassigned.
     *
     * @return current operator
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Returns the number of cycles run so far.
     *
     * @return cycle count
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Restores the cycle count when a park is loaded back from storage.
     *
     * @param cycles previously recorded cycle count
     */
    protected void restoreCyclesRun(int cycles) {
        this.cyclesRun = Math.max(0, cycles);
    }

    /**
     * Returns an unmodifiable copy of the waiting line so external code cannot
     * mutate the internal queue.
     *
     * @return unmodifiable list of waiting visitors in arrival order
     */
    public List<Visitor> getWaitingLine() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /**
     * Returns an unmodifiable copy of the served history.
     *
     * @return unmodifiable list of served visitors
     */
    public List<Visitor> getServedHistory() {
        return Collections.unmodifiableList(new ArrayList<>(servedHistory));
    }

    /**
     * Common details shared by all attractions, used by subclass {@code toString}.
     *
     * @return common attraction details as readable text
     */
    protected String commonDetails() {
        String operatorName = operator == null ? "none" : operator.getName();
        return "ID: " + id
                + " | Name: " + name
                + " | Kind: " + getKind()
                + " | Capacity/cycle: " + capacityPerCycle
                + " | Operator: " + operatorName
                + " | Waiting: " + waitingLine.size()
                + " | Served: " + servedHistory.size()
                + " | Cycles: " + cyclesRun;
    }
}

