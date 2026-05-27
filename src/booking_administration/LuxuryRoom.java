package booking_administration;

// Κλάση για πολυτελές δωμάτιο ξενοδοχείου
public class LuxuryRoom extends Room {

    // Επιπλέον χαρακτηριστικό: ύπαρξη jacuzzi
    private boolean jacuzzi;

    public LuxuryRoom(String roomNumber, boolean jacuzzi) {
        // Το κόστος υπολογίζεται δυναμικά
        super(roomNumber, "", calculateCost(jacuzzi), 2, true);
        this.jacuzzi = jacuzzi;
    }

    // Υπολογισμός ημερήσιου κόστους με βάση την ύπαρξη jacuzzi
    private static double calculateCost(boolean jacuzzi) {
        double base = 176 * 1.5; // βασική τιμή για κατηγορία luxury
        if (jacuzzi) base *= 1.1; // αύξηση τιμής για jacuzzi
        return base;
    }

    // Επιστρέφει αν υπάρχει jacuzzi στο δωμάτιο
    public boolean hasJacuzzi() {
        return jacuzzi;
    }
}
