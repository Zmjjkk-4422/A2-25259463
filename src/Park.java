import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of attractions in the theme park.
 *
 * <p>The park can:</p>
 * <ul>
 *     <li>register many attractions and retrieve any one directly by its
 *         identifier in a single step - a {@link HashMap} associates each ID
 *         with its attraction;</li>
 *     <li>report how many seats each attraction has served (a repeat visit on
 *         the same attraction still counts as another seat);</li>
 *     <li>report how many <em>distinct</em> visitors the park has admitted
 *         across the day, so a visitor who attended more than once counts only
 *         once - a {@link HashSet} removes the duplicates, relying on
 *         {@link Visitor#equals(Object)} and {@link Visitor#hashCode()};</li>
 *     <li>keep a park-wide total of visitors served, updated safely when
 *         several attractions run concurrently (Part 8).</li>
 * </ul>
 */
public class Park {

    /** Attractions keyed by their numeric ID for one-step lookup. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** Park-wide total of visitors served; updated under synchronization. */
    private int totalServed;

    /**
     * Registers an attraction with the park.
     *
     * @param attraction the attraction to register
     * @return a log message describing the outcome
     */
    public String registerAttraction(Attraction attraction) {
        if (attraction == null) {
            return "WARNING: Attraction not registered: it is missing.";
        }
        if (attractions.containsKey(attraction.getId())) {
            return "WARNING: " + attraction.getName() + " is not registered: ID "
                    + attraction.getId() + " already exists.";
        }
        attractions.put(attraction.getId(), attraction);
        return "SUCCESS: Registered " + attraction.getKind() + " \"" + attraction.getName()
                + "\" (ID " + attraction.getId() + ").";
    }

    /**
     * Finds an attraction directly by its identifier.
     *
     * @param id numeric attraction ID
     * @return the matching attraction, or {@code null} if none matches
     */
    public Attraction findById(String id) {
        if (id == null) {
            return null;
        }
        return attractions.get(id);
    }

    /**
     * Returns all registered attractions.
     *
     * @return collection of registered attractions
     */
    public Collection<Attraction> getAttractions() {
        return attractions.values();
    }

    /**
     * Prints a per-attraction report of how many seats have been served.
     */
    public void reportSeatsServed() {
        System.out.println("Seats served per attraction:");
        if (attractions.isEmpty()) {
            System.out.println("  (no attractions registered)");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("  - " + attraction.getKind() + " \"" + attraction.getName()
                    + "\" (ID " + attraction.getId() + "): " + attraction.servedCount() + " seat(s).");
        }
    }

    /**
     * Counts how many distinct visitors have been admitted across all
     * attractions. A visitor who attended several attractions or several
     * cycles is counted only once.
     *
     * @return number of distinct admitted visitors
     */
    public int distinctAdmittedCount() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getServedHistory());
        }
        return distinct.size();
    }

    /**
     * Adds to the park-wide served total. This method is synchronized so that
     * concurrent attractions cannot corrupt the shared counter.
     *
     * @param number number of visitors served in the latest cycle
     */
    public synchronized void addToTotal(int number) {
        this.totalServed += number;
    }

    /**
     * Returns the park-wide served total.
     *
     * @return total visitors served across the park
     */
    public synchronized int getTotalServed() {
        return totalServed;
    }

    /** Resets the park-wide total to zero before a concurrent demonstration. */
    public synchronized void resetTotal() {
        this.totalServed = 0;
    }
}

