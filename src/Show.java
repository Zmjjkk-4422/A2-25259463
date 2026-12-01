/**
 * A show attraction, such as a live stage performance.
 *
 * <p>A show extends {@link Attraction} but does <em>not</em> implement
 * {@link Inspectable}: performers on a stage need no technical safety
 * inspection. Unlike a ride, a show runs whether or not anyone is waiting - a
 * performance goes ahead even to an empty house, and an empty performance
 * still counts as one cycle.</p>
 */
public class Show extends Attraction {

    /** Genre of the show, for example "Magic" or "Acrobatics". */
    private final String genre;

    /**
     * Creates a show with its core details and genre.
     *
     * @param id               numeric-only identifier
     * @param name             display name
     * @param capacityPerCycle maximum audience per performance
     * @param genre            show genre; must not be blank
     */
    public Show(String id, String name, int capacityPerCycle, String genre) {
        super(id, name, capacityPerCycle);
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Show genre must not be blank.");
        }
        this.genre = genre.trim();
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true}: a show runs even to an empty house
     */
    @Override
    protected boolean runsToEmptyHouse() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * @return the label "Show"
     */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * Returns the show genre.
     *
     * @return genre
     */
    public String getGenre() {
        return genre;
    }

    /**
     * {@inheritDoc}
     *
     * @return show details plus genre
     */
    @Override
    public String toString() {
        return commonDetails() + " | Genre: " + genre;
    }
}

