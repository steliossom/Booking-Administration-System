package booking_administration;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

public class Hotel {

    // Βασικά στοιχεία ξενοδοχείου
    private String name;
    private String location;
    private double rating; // 2.0 - 5.0

    // Διαθέσιμα αντικείμενα προς ενοικίαση (δωμάτια, οχήματα, αίθουσες)
    private final List<Rental> rentals = new ArrayList<>();

    // Λίστα με όλες τις κρατήσεις
    private final List<Reservation> reservations = new ArrayList<>();

    // Χάρτης για γρήγορη αναζήτηση κρατήσεων με βάση το ID
    private final Map<Integer, Reservation> reservationById = new HashMap<>();

    // Χάρτης που ομαδοποιεί κρατήσεις ανά πελάτη
    private final Map<String, List<Reservation>> reservationsByCustomer = new HashMap<>();


    public Hotel(String name, String location, double rating) {
        this.name = name;
        this.location = location;

        // Έλεγχος εγκυρότητας αξιολόγησης
        if (rating < 2.0 || rating > 5.0)
            throw new IllegalArgumentException("Η αξιολόγηση πρέπει να είναι μεταξύ 2.0 και 5.0");

        this.rating = rating;
    }


    // Προσθέτει νέο Rental στη λίστα
    public void addRental(Rental rental) {
        rentals.add(rental);
    }

    // Αφαιρεί Rental μόνο αν δεν υπάρχουν κρατήσεις που το χρησιμοποιούν
    public boolean removeRental(int rentalId) {
        boolean active = reservations.stream()
                .anyMatch(r -> r.getRental().getId() == rentalId);

        if (active) return false;

        return rentals.removeIf(r -> r.getId() == rentalId);
    }

    public List<Rental> getRentals() {
        return rentals;
    }


    // Έλεγχος διαθεσιμότητας αντικειμένου για συγκεκριμένη περίοδο
    public boolean isAvailable(Rental r, LocalDate start, LocalDate end) {
        for (Reservation res : reservations) {
            if (res.getRental().equals(r) && res.overlaps(start, end))
                return false;
        }
        return true;
    }


    // Δημιουργεί νέα κράτηση αν υπάρχει διαθεσιμότητα
    public Reservation makeReservation(String customer, Rental r, LocalDate start, LocalDate end) {
        if (!isAvailable(r, start, end))
            throw new IllegalStateException("Το αντικείμενο δεν είναι διαθέσιμο σε αυτή την περίοδο");

        Reservation res = new Reservation(customer, start, end, r);

        // Αποθηκεύεται παντού για ευκολία αναζήτησης
        reservations.add(res);
        reservationById.put(res.getId(), res);
        reservationsByCustomer.computeIfAbsent(customer, k -> new ArrayList<>()).add(res);

        System.out.println("Reservation successful. Total cost: " + res.getCost());
        return res;
    }


    // Αναζήτηση κράτησης με βάση το ID
    public Reservation findById(int id) {
        return reservationById.get(id);
    }

    // Αναζήτηση κρατήσεων με βάση πελάτη
    public List<Reservation> findByCustomer(String customer) {
        return reservationsByCustomer.getOrDefault(customer, Collections.emptyList());
    }

    // Αναζήτηση κρατήσεων ενεργών σε συγκεκριμένη ημερομηνία
    public List<Reservation> findByDate(LocalDate date) {
        return reservations.stream()
                .filter(r -> r.activeOn(date))
                .collect(Collectors.toList());
    }


    // Διαγραφή κράτησης
    public boolean deleteReservation(int id) {
        Reservation res = reservationById.remove(id);
        if (res == null) return false;

        reservations.remove(res);
        List<Reservation> custList = reservationsByCustomer.get(res.getCustomerName());
        if (custList != null) custList.remove(res);
        return true;
    }


    // Επιστρέφει τύπους αντικειμένων που είναι κατειλημμένα σε συγκεκριμένη ημερομηνία
    public Set<String> occupiedTypesOn(LocalDate date) {
        return reservations.stream()
                .filter(r -> r.activeOn(date))
                .map(r -> r.getRental().getType())
                .collect(Collectors.toSet());
    }

    // Ομαδοποίηση κατειλημμένων δωματίων ανά τύπο
    public Map<String, Long> occupiedRoomsByType(LocalDate date) {
        return reservations.stream()
                .filter(r -> r.activeOn(date) && r.getRental() instanceof Room)
                .map(r -> r.getRental().getType())
                .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
    }

    // Υπολογισμός μηνιαίων εσόδων
    public double monthlyRevenue(Month month, int year) {
        return reservations.stream()
                .filter(r ->
                        (r.getStart().getMonth() == month && r.getStart().getYear() == year) ||
                        (r.getEnd().getMonth() == month && r.getEnd().getYear() == year)
                )
                .mapToDouble(Reservation::getCost)
                .sum();
    }


    public double getRating() { return rating; }

    // Αλλαγή αξιολόγησης με έλεγχο εγκυρότητας
    public void setRating(double rating) {
        if (rating < 2.0 || rating > 5.0)
            throw new IllegalArgumentException("Rating must be between 2.0 and 5.0");
        this.rating = rating;
    }

    // Επιστρέφει πόσα δωμάτια ανά κατηγορία είναι κατειλημμένα
    public Map<String, Integer> occupiedRoomsPerCategory(LocalDate date) {
        int standardCount = 0;
        int luxuryCount = 0;

        for (Reservation r : reservations) {
            if (!date.isBefore(r.getStart()) && !date.isAfter(r.getEnd())) {
                Rental rent = r.getRental();
                if (rent instanceof StandardRoom) {
                    standardCount++;
                } else if (rent instanceof LuxuryRoom) {
                    luxuryCount++;
                }
            }
        }

        Map<String, Integer> result = new HashMap<>();
        result.put("Standard", standardCount);
        result.put("Luxury", luxuryCount);
        return result;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {
        return name;
    }
}
