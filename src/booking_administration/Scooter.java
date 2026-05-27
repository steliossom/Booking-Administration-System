package booking_administration;

public class Scooter extends Vehicle {

    // Σταθερό κόστος ενοικίασης ανά ημέρα για ένα Scooter
    private static final double COST_PER_DAY = 20.0;

    public Scooter(String licensePlate) {
        // Κλήση του κατασκευαστή της υπερκλάσης Vehicle
        // Όρισμα: τύπος ("Scooter"), κόστος ανά ημέρα, πινακίδα κυκλοφορίας
        super("Scooter", COST_PER_DAY, licensePlate);
    }

    // Επιστρέφει τον τύπο του ενοικιαζόμενου
    @Override
    public String getType() {
        return "Scooter";
    }
}
