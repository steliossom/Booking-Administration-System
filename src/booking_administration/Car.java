package booking_administration;

// Κλάση για αυτοκίνητο προς ενοικίαση
public class Car extends Vehicle {

    // Σταθερό κόστος ενοικίασης ανά ημέρα
    private static final double COST_PER_DAY = 50.0;

    public Car(String licensePlate) {
        // Ορίζεται ο τύπος και το κόστος του οχήματος
        super("Car", COST_PER_DAY, licensePlate);
    }

    // Τύπος οχήματος (σε μορφή κειμένου για εμφάνιση)
    @Override
    public String getType() {
        return "Αυτοκίνητο";
    }
}
