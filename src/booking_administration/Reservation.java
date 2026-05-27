package booking_administration;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Κλάση που αναπαριστά μία κράτηση (reservation)
public class Reservation {

    // Μετρητής για αυτόματη παραγωγή μοναδικών IDs
    private static int counter = 1000;

    // Στοιχεία κράτησης
    private final int id;
    private final String customerName;
    private final LocalDate start;
    private final LocalDate end;
    private final Rental rental;
    private final double cost;

    public Reservation(String customerName, LocalDate start, LocalDate end, Rental rental) {
        // Έλεγχος εγκυρότητας ημερομηνιών
        if (end.isBefore(start))
            throw new IllegalArgumentException("Η ημερομηνία λήξης δεν μπορεί να είναι πριν από την ημερομηνία έναρξης");

        this.id = counter++;              // Αυτόματο ID
        this.customerName = customerName; // Όνομα πελάτη
        this.start = start;               // Ημερομηνία έναρξης
        this.end = end;                   // Ημερομηνία λήξης
        this.rental = rental;             // Αντικείμενο προς ενοικίαση
        this.cost = calculateCost();      // Υπολογισμός συνολικού κόστους
    }

    // Υπολογισμός κόστους βάσει ημερών και ημερήσιου κόστους
    private double calculateCost() {
        long days = ChronoUnit.DAYS.between(start, end);

        // Αν η ίδια ημέρα θεωρείται 1 ημέρα χρέωσης
        if (days == 0) days = 1;

        return days * rental.getDailyCost();
    }

    // Getters για εμφάνιση/αναζήτηση στοιχείων κράτησης
    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }
    public Rental getRental() { return rental; }
    public double getCost() { return cost; }

    // Έλεγχος αν δύο περιόδοι κράτησης επικαλύπτονται
    public boolean overlaps(LocalDate s, LocalDate e) {
        return !(e.isBefore(start) || s.isAfter(end));
    }

    // Έλεγχος αν η κράτηση είναι ενεργή σε συγκεκριμένη ημερομηνία
    public boolean activeOn(LocalDate date) {
        return !(date.isBefore(start) || date.isAfter(end));
    }

    // Μορφοποιημένη αναπαράσταση της κράτησης
    @Override
    public String toString() {
        return "Reservation{" +
                "id=" + id +
                ", customer='" + customerName + '\'' +
                ", rental=" + rental.getId() +
                ", start=" + start +
                ", end=" + end +
                ", cost=" + cost +
                '}';
    }
}
