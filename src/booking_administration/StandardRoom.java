package booking_administration;

public class StandardRoom extends Room {

    public StandardRoom(String roomNumber, int beds, boolean hasView) {
        super(roomNumber, "", calculateCost(beds, hasView), beds, hasView);
    }

    // Μέθοδος υπολογισμού κόστους ανάλογα με τα κρεβάτια και αν έχει θέα
    private static double calculateCost(int beds, boolean hasView) {
        double base = 100; // Βασικό κόστος για 1 κρεβάτι χωρίς θέα

        // Συντελεστής πολλαπλασιασμού ανάλογα με τα κρεβάτια
        double factor = switch (beds) {
            case 1 -> 1.0;   // 1 κρεβάτι → βασικό κόστος
            case 2 -> 1.6;   // 2 κρεβάτια → 60% αύξηση
            case 3 -> 2.1;   // 3 κρεβάτια → 110% αύξηση
            default -> 1.0;  // Άλλα δεν υποστηρίζονται → 1.0
        };

        // Αν το δωμάτιο έχει θέα, αυξάνεται κατά 10%
        if (hasView) factor *= 1.1;

        // Επιστρέφεται το τελικό κόστος
        return base * factor;
    }
}
