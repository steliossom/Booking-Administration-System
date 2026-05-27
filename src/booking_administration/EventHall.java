package booking_administration;

public class EventHall implements Rental {

    // Μοναδικό αναγνωριστικό για κάθε αίθουσα (παράγεται αυτόματα)
    private final int id;

    // Τύπος που δηλώνει ότι το Rental είναι αίθουσα εκδηλώσεων
    private final String type;

    // Η ημερήσια χρέωση ενοικίασης
    private final double dailyCost;

    // Μοναδικό όνομα αίθουσας (π.χ. "Athens Hall")
    private String name;

    // Σταθερό κόστος ανά ημέρα
    private static final double COST_PER_DAY = 400.0;

    public EventHall(String name) {
        this.id = Rental.nextId();      // Δημιουργεί νέο μοναδικό ID
        this.type = "Event Hall";       // Ο τύπος του rental
        this.dailyCost = COST_PER_DAY;  // Σταθερή τιμή ενοικίου
        this.name = name;
    }

    // Επιστρέφει το όνομα της αίθουσας
    public String getName() {
        return name;
    }

    // Επιστρέφει το μοναδικό ID
    @Override
    public int getId() {
        return id;
    }

    // Επιστρέφει τον τύπο rental
    @Override
    public String getType() {
        return type;
    }

    // Επιστρέφει το ημερήσιο κόστος ενοικίασης
    @Override
    public double getDailyCost() {
        return dailyCost;
    }

    // Εμφανίζει το όνομα της αίθουσας
    @Override
    public String toString() {
        return name;
    }
}
