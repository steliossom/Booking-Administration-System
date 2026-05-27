package booking_administration;

public abstract class Vehicle implements Rental {

    // Μοναδικό αναγνωριστικό για κάθε όχημα (παράγεται από το Rental.nextId())
    protected final int id;

    // Ο τύπος του οχήματος (π.χ. "Car", "Scooter" κλπ.)
    protected final String type;

    // Η ημερήσια χρέωση ενοικίασης
    protected final double dailyCost;

    // Μοναδικός αριθμός κυκλοφορίας
    protected String licensePlate;

    public Vehicle(String type, double dailyCost, String licensePlate) {
        this.id = Rental.nextId();       // Παίρνει αυτόματα ένα νέο ID
        this.type = type;
        this.dailyCost = dailyCost;
        this.licensePlate = licensePlate;
    }

    // Επιστρέφει τον αριθμό κυκλοφορίας
    public String getLicensePlate() {
        return licensePlate;
    }

    // Επιστρέφει το ID του οχήματος
    @Override
    public int getId() {
        return id;
    }

    // Επιστρέφει τον τύπο οχήματος
    @Override
    public String getType() {
        return type;
    }

    // Επιστρέφει την ημερήσια χρέωση ενοικίασης
    @Override
    public double getDailyCost() {
        return dailyCost;
    }

    // Επιστρέφει αναπαράσταση του οχήματος σε String για εμφάνιση
    @Override
    public String toString() {
        return getType() + " (" + licensePlate + ")";
    }
}
