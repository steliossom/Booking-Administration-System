package booking_administration;

public class Quad extends Vehicle {

    // Σταθερό ημερήσιο κόστος για Quad
    private static final double COST_PER_DAY = 30.0;

    public Quad(String licensePlate) {
        // Καλεί τον constructor της Vehicle και δηλώνει τύπο, κόστος και πινακίδα
        super("Quad", COST_PER_DAY, licensePlate);
    }

    // Υπερκαλύπτει το getType ώστε να εμφανίζει την ελληνική ονομασία
    @Override
    public String getType() {
        return "Γουρούνα";
    }
}
