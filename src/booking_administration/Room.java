package booking_administration;

public abstract class Room implements Rental {

    // Μοναδικό ID για κάθε δωμάτιο
    private final int id;

    // Τύπος δωματίου ("Standard", "Luxury", κλπ.)
    private final String type;

    // Κόστος ανά ημέρα ενοικίασης
    private final double dailyCost;

    // Αριθμός δωματίου
    protected String roomNumber;

    // Αριθμός κρεβατιών
    protected int beds;

    // Υπάρχει θέα ή όχι
    protected boolean hasView;

    public Room(String roomNumber, String type, double dailyCost, int beds, boolean hasView) {
        this.id = Rental.nextId();  // Παράγει μοναδικό ID για κάθε δωμάτιο
        this.type = type;            // Αποθηκεύει τον τύπο δωματίου
        this.dailyCost = dailyCost;  // Αποθηκεύει το κόστος ανά ημέρα
        this.roomNumber = roomNumber; // Θέτει τον αριθμό δωματίου
        this.beds = beds;             // Θέτει τον αριθμό κρεβατιών
        this.hasView = hasView;       // Θέτει αν έχει θέα
    }

    // Επιστρέφει το μοναδικό ID του δωματίου
    @Override
    public int getId() {
        return id;
    }

    // Επιστρέφει τον τύπο του δωματίου
    @Override
    public String getType() {
        return type;
    }

    // Επιστρέφει το κόστος ανά ημέρα
    @Override
    public double getDailyCost() {
        return dailyCost;
    }

    // Επιστρέφει τον αριθμό δωματίου
    public String getRoomNumber() {
        return roomNumber;
    }

    // Επιστρέφει τον αριθμό κρεβατιών
    public int getBeds() {
        return beds;
    }

    // Επιστρέφει αν το δωμάτιο έχει θέα
    public boolean hasView() {
        return hasView;
    }

    // Επιστρέφει αναπαράσταση του δωματίου σε μορφή String
    @Override
    public String toString() {
        return type + " " + roomNumber; // π.χ. "Standard 101"
    }
}
