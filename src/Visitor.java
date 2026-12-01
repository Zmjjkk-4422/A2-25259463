/**
 * A visitor who comes to the theme park to join attractions.
 *
 * <p>A visitor has a numeric-only ID, a name, an age and a ticket type
 * (Adult, Child or Senior). The class implements {@link Comparable} so a
 * collection of visitors can be ordered by age directly. Two visitor objects
 * are recognised as the same person when their IDs match, which lets the park
 * count a repeat visitor only once.</p>
 */
public class Visitor implements Comparable<Visitor> {

    /** Numeric-only identifier of the visitor, for example "501". */
    private final String id;

    /** Full name of the visitor. */
    private final String name;

    /** Age of the visitor in years. */
    private final int age;

    /** Ticket type: "Adult", "Child" or "Senior". */
    private final String ticketType;

    /**
     * Creates a visitor after validating the details.
     *
     * @param id         numeric-only identifier; digits only
     * @param name       full name; must not be blank
     * @param age        age in years; between 0 and 120
     * @param ticketType ticket type; must not be blank
     * @throws IllegalArgumentException if any detail is invalid
     */
    public Visitor(String id, String name, int age, String ticketType) {
        if (id == null || !isDigitsOnly(id)) {
            throw new IllegalArgumentException("Visitor ID must contain digits only.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor name must not be blank.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Visitor age must be between 0 and 120.");
        }
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.age = age;
        this.ticketType = ticketType.trim();
    }

    /**
     * Creates a visitor with the default ticket type "Adult".
     *
     * @param id   numeric-only identifier
     * @param name full name
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Adult");
    }

    /**
     * Checks whether a text contains digits only.
     *
     * @param text the text to check
     * @return {@code true} if every character is a digit and the text is not empty
     */
    private static boolean isDigitsOnly(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the visitor ID.
     *
     * @return numeric-only ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the visitor name.
     *
     * @return full name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the visitor age.
     *
     * @return age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns the ticket type.
     *
     * @return ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, youngest first. IDs break any age tie so the
     * ordering stays deterministic.
     *
     * @param other the visitor to compare against
     * @return negative, zero or positive as this visitor is younger, the same
     *         age, or older than the other
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(this.age, other.age);
        if (byAge != 0) {
            return byAge;
        }
        return this.id.compareTo(other.id);
    }

    /**
     * Two visitors are the same person when they share the same numeric ID.
     *
     * @param o the object to compare against
     * @return {@code true} if both visitors have the same ID
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || !(o instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) o;
        return this.id.equals(other.id);
    }

    /**
     * Returns a hash code based on the ID, matching the {@link #equals(Object)}
     * contract.
     *
     * @return ID-based hash code
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * {@inheritDoc}
     *
     * @return all visitor details in readable form
     */
    @Override
    public String toString() {
        return "Visitor ID: " + id
                + " | Name: " + name
                + " | Age: " + age
                + " | Ticket: " + ticketType;
    }
}

