import java.util.Comparator;

/**
 * Orders visitors first by name, then by ticket type for visitors who share
 * the same name.
 *
 * <p>This second ordering is fully independent of age, so it cannot rely on
 * the {@link Comparable} ordering built into {@link Visitor}. A dedicated
 * {@link Comparator} supplies this alternative ordering instead.</p>
 */
public class NameThenTicketComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, breaking ties with ticket type.
     *
     * @param first  first visitor
     * @param second second visitor
     * @return negative, zero or positive according to the name then ticket order
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        return first.getTicketType().compareTo(second.getTicketType());
    }
}

