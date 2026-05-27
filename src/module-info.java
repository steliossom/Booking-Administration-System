//Μπέλλος Βασίλειος - 3212022119
module booking_administration {

    // Απαιτήσεις module: χρειαζόμαστε τα πακέτα JavaFX για έλεγχο UI και FXML
    requires javafx.controls; // Παρέχει τα βασικά UI controls (Button, TableView, ListView, κλπ.)
    requires javafx.fxml;     // Παρέχει υποστήριξη για φόρμες FXML

    // Δηλώνουμε ποιο πακέτο εξάγουμε προς χρήση από άλλα modules
    exports booking_administration; 

    // Επιτρέπουμε στο JavaFX να έχει πρόσβαση στα package classes για FXML injection
    opens booking_administration to javafx.fxml; 
}