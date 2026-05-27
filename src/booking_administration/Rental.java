package booking_administration;

import java.util.concurrent.atomic.AtomicInteger;

public interface Rental {

    // Για τον μοναδικό αριθμό ID
    AtomicInteger COUNTER = new AtomicInteger(1);

    // Abstract methods που πρέπει να υλοποιήσουν οι κλάσεις
    int getId();
    String getType();
    double getDailyCost();

    // Default μέθοδος για κοινή λειτουργία
    default String toStringInfo() {
        return getType() + " (ID: " + getId() + ", €" + getDailyCost() + "/day)";
    }

    // Στατική μέθοδος για παραγωγή νέου ID
    static int nextId() {
        return COUNTER.getAndIncrement();
    }
}
