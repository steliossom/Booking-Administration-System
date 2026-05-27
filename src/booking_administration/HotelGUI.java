package booking_administration;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.*;

public class HotelGUI extends Application {

    private Hotel currentHotel; // Το ξενοδοχείο που διαχειριζόμαστε

    private TableView<Reservation> reservationTable; // Πίνακας για τις κρατήσεις
    private ObservableList<Reservation> reservationData; // Δεδομένα του πίνακα
    private ListView<Rental> rentalListView; // Λίστα με τα ενοικιαζόμενα

    private Label hotelInfoLabel; // Ετικέτα που εμφανίζει πληροφορίες ξενοδοχείου

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        // Δημιουργία δείγματος ξενοδοχείου
        Hotel h1 = new Hotel("Grand Hotel", "Αθήνα", 5.0);
        currentHotel = h1;

        // Προσθήκη δειγματικών ενοικιαζόμενων
        List<Rental> grandHotelRentals = Arrays.asList(
                new StandardRoom("101", 2, true),
                new LuxuryRoom("201", true),
                new Car("ΑΑΑ1234"),
                new Scooter("ΣΣΣ123"),
                new Quad("ΒΒΒ777"),
                new EventHall("Ερατώ")
        );
        setupSampleRentals(h1, grandHotelRentals);

        hotelInfoLabel = new Label();
        updateHotelInfoLabel(); // Ενημέρωση της ετικέτας με πληροφορίες ξενοδοχείου

        // Δημιουργία πίνακα κρατήσεων
        reservationTable = new TableView<>();
        reservationData = FXCollections.observableArrayList();

        // Δημιουργία στηλών πίνακα
        TableColumn<Reservation, Integer> idCol = new TableColumn<>("Κωδικός");
        idCol.setPrefWidth(80);
        idCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getId()));

        TableColumn<Reservation, String> customerCol = new TableColumn<>("Πελάτης");
        customerCol.setPrefWidth(150);
        customerCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCustomerName()));

        TableColumn<Reservation, String> rentalCol = new TableColumn<>("Ενοικιαζόμενο");
        rentalCol.setPrefWidth(200);
        rentalCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getRental().toString()));

        TableColumn<Reservation, String> startCol = new TableColumn<>("Έναρξη");
        startCol.setPrefWidth(140);
        startCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getStart().toString()));

        TableColumn<Reservation, String> endCol = new TableColumn<>("Λήξη");
        endCol.setPrefWidth(140);
        endCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getEnd().toString()));

        TableColumn<Reservation, String> costCol = new TableColumn<>("Κόστος");
        costCol.setPrefWidth(100);
        costCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f €", cell.getValue().getCost())
        ));

        reservationTable.getColumns().addAll(idCol, customerCol, rentalCol, startCol, endCol, costCol);
        reservationTable.setItems(reservationData); // Σύνδεση δεδομένων με τον πίνακα

        // Δημιουργία λίστας ενοικιαζόμενων
        rentalListView = new ListView<>();

        // Επιλογή ημερομηνιών για κράτηση
        DatePicker startPicker = new DatePicker(LocalDate.now());
        DatePicker endPicker = new DatePicker(LocalDate.now());

        // Όταν αλλάζει η ημερομηνία, ενημερώνονται τα διαθέσιμα ενοικιαζόμενα
        startPicker.setOnAction(e -> updateRentalList());
        endPicker.setOnAction(e -> updateRentalList());

        // Προσαρμοσμένο CellFactory για λίστα ενοικιαζόμενων
        rentalListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Rental rental, boolean empty) {
                super.updateItem(rental, empty);
                if (empty || rental == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(rental.toString());
                    if (currentHotel != null && startPicker.getValue() != null && endPicker.getValue() != null) {
                        // Χρωματισμός ανάλογα με τη διαθεσιμότητα (πράσινο διαθέσιμο, κόκκινο κατειλημμένο)
                        boolean available = currentHotel.isAvailable(rental, startPicker.getValue(), endPicker.getValue());
                        setStyle(available ? "-fx-background-color: lightgreen" : "-fx-background-color: lightcoral");
                    }
                }
            }
        });

        // Διπλό κλικ σε ενοικιαζόμενο για δημιουργία κράτησης
        rentalListView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                Rental selected = rentalListView.getSelectionModel().getSelectedItem();
                if (selected != null && currentHotel != null) {
                    LocalDate s = startPicker.getValue();
                    LocalDate e = endPicker.getValue();
                    if (!currentHotel.isAvailable(selected, s, e)) {
                        alert("Μη διαθέσιμο", "Το ενοικιαζόμενο δεν είναι διαθέσιμο εκείνες τις ημερομηνίες!");
                        return;
                    }
                    TextInputDialog dialog = new TextInputDialog();
                    dialog.setTitle("Κράτηση");
                    dialog.setHeaderText("Εισάγετε το όνομα πελάτη:");
                    dialog.showAndWait().ifPresent(name -> {
                        Reservation r = currentHotel.makeReservation(name, selected, s, e);
                        reservationData.add(r); // Προσθήκη νέας κράτησης στον πίνακα
                        alert("Επιτυχία", "Η κράτηση δημιουργήθηκε! Κόστος: €" + String.format("%.2f", r.getCost()));
                    });
                }
            }
        });

        // Κουμπιά διαχείρισης
        Button deleteBtn = new Button("Διαγραφή κράτησης");
        deleteBtn.setOnAction(e -> {
            Reservation r = reservationTable.getSelectionModel().getSelectedItem();
            if (r == null || currentHotel == null) return;
            currentHotel.deleteReservation(r.getId()); // Διαγραφή κράτησης από ξενοδοχείο
            reservationData.remove(r); // Αφαίρεση από πίνακα
        });

        Button revenueBtn = new Button("Έσοδα αυτό το μήνα");
        revenueBtn.setOnAction(e -> {
            double rev = currentHotel.monthlyRevenue(LocalDate.now().getMonth(), LocalDate.now().getYear());
            alert("Έσοδα", "Έσοδα αυτό το μήνα: €" + String.format("%.2f", rev));
        });

        Button findIdBtn = new Button("Εύρεση με κωδικό");
        findIdBtn.setOnAction(e -> {
            if (currentHotel == null) {
                alert("Σφάλμα", "Επιλέξτε ξενοδοχείο πρώτα!");
                return;
            }
            TextInputDialog d = new TextInputDialog();
            d.setHeaderText("Εισάγετε τον κωδικό της κράτησης");
            d.showAndWait().ifPresent(id -> {
                try {
                    int code = Integer.parseInt(id.trim());
                    Reservation r = currentHotel.findById(code);
                    if (r == null) {
                        reservationData.clear();
                        alert("Αποτελέσματα", "Δεν βρέθηκε κράτηση με κωδικό: " + code);
                    } else {
                        reservationData.setAll(r);
                    }
                } catch (NumberFormatException ex) {
                    alert("Σφάλμα", "Ο κωδικός πρέπει να είναι αριθμός");
                }
            });
        });

        Button findByDateBtn = new Button("Αναζήτηση ανά ημερομηνία");
        findByDateBtn.setOnAction(e -> {
            if (currentHotel == null) {
                alert("Σφάλμα", "Επιλέξτε ξενοδοχείο πρώτα!");
                return;
            }
            LocalDate date = startPicker.getValue();
            if (date == null) {
                alert("Σφάλμα", "Επιλέξτε ημερομηνία!");
                return;
            }
            List<Reservation> results = currentHotel.findByDate(date);
            if (results.isEmpty()) {
                reservationData.clear();
                alert("Αποτελέσματα", "Δεν υπάρχουν κρατήσεις για την " + date);
            } else {
                reservationData.setAll(results);
            }
        });

        Button findCustomerBtn = new Button("Εύρεση με όνομα πελάτη");
        findCustomerBtn.setOnAction(e -> {
            TextInputDialog d = new TextInputDialog();
            d.setHeaderText("Εισάγετε το όνομα πελάτη");
            d.showAndWait().ifPresent(name -> {
                List<Reservation> list = currentHotel.findByCustomer(name);
                reservationData.setAll(list);
            });
        });

        Button occupancyBtn = new Button("Κατειλημμένα δωμάτια");
        occupancyBtn.setOnAction(e -> {
            LocalDate d = startPicker.getValue();
            if (d == null) {
                alert("Σφάλμα", "Επιλέξτε ημέρα!");
                return;
            }
            Map<String, Integer> m = currentHotel.occupiedRoomsPerCategory(d);
            int standard = m.getOrDefault("Standard", 0);
            int luxury = m.getOrDefault("Luxury", 0);
            alert("Κατειλημμένα δωμάτια (" + d + ")",
                    "Απλά: " + standard + "\n" +
                    "Πολυτελή: " + luxury);
        });

        Button addRentalBtn = new Button("Προσθήκη ενοικιαζόμενου");
        addRentalBtn.setOnAction(e -> showRentalCreationDialog());

        Button removeRentalBtn = new Button("Αφαίρεση ενοικιαζόμενου");
        removeRentalBtn.setOnAction(e -> {
            Rental selected = rentalListView.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            boolean ok = currentHotel.removeRental(selected.getId());
            alert(ok ? "Διαγράφηκε" : "Σφάλμα",
                    ok ? "Το ενοικιαζόμενο διαγράφηκε" : "Δεν μπορεί να διαγραφεί - ενεργές κρατήσεις");
            updateRentalList();
        });

        HBox actions = new HBox(10, deleteBtn, revenueBtn, findIdBtn, findCustomerBtn,
                findByDateBtn, occupancyBtn, addRentalBtn, removeRentalBtn);
        actions.setPadding(new Insets(10));

        // Σύνθεση UI
        VBox root = new VBox(10, hotelInfoLabel, startPicker, endPicker, rentalListView, reservationTable, actions);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 1050, 650);
        stage.setTitle("Σύστημα διαχείρισης κρατήσεων ξενοδοχείων");
        stage.setScene(scene);
        stage.show();

        updateRentalList();
        updateReservationTable();
    }

    // Ενημέρωση ετικέτας πληροφοριών ξενοδοχείου
    private void updateHotelInfoLabel() {
        if (currentHotel != null) {
            hotelInfoLabel.setText("Ξενοδοχείο: " + currentHotel.toString() +
                    " | Τοποθεσία: " + currentHotel.getLocation() +
                    " | Αξιολόγηση: " + currentHotel.getRating() + " ★");
        }
    }

    // Παράθυρο δημιουργίας νέου ενοικιαζόμενου
    private void showRentalCreationDialog() {
        ChoiceDialog<String> typeDialog = new ChoiceDialog<>(
                "Απλό δωμάτιο", "Πολυτελές δωμάτιο", "Αυτοκίνητο", "Scooter", "Γουρούνα", "Αίθουσα εκδηλώσεων");
        typeDialog.setHeaderText("Επιλέξτε τύπο ενοικιαζόμενου για δημιουργία");
        typeDialog.showAndWait().ifPresent(type -> {
        	switch (type) {
            case "Απλό δωμάτιο" -> createStandardRoomDialog();
            case "Πολυτελές δωμάτιο" -> createLuxuryRoomDialog();
            case "Αυτοκίνητο" -> createCarDialog();
            case "Scooter" -> createScooterDialog();
            case "Γουρούνα" -> createQuadDialog();
            case "Αίθουσα εκδηλώσεων" -> {
                boolean exists = currentHotel.getRentals().stream()
                        .anyMatch(r -> r instanceof EventHall);

                if (!exists) {
                    currentHotel.addRental(new EventHall("Ερατώ"));
                    alert("Προστέθηκε", "Η αίθουσα εκδηλώσεων προστέθηκε!");
                } else {
                    alert("Ήδη υπάρχει", "Υπάρχει ήδη αίθουσα 'Ερατώ'");
                }

                updateRentalList();
            }
        	}
        });
    }

    // Δημιουργία απλού δωματίου
    private void createStandardRoomDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Δημιουργία απλού δωματίου");
        TextField roomNumber = new TextField();
        TextField bedsField = new TextField();
        CheckBox viewBox = new CheckBox("Θέα");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.addRow(0, new Label("Δωμάτιο:"), roomNumber);
        grid.addRow(1, new Label("Κρεβάτια:"), bedsField);
        grid.addRow(2, viewBox);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                currentHotel.addRental(new StandardRoom(roomNumber.getText(),
                        Integer.parseInt(bedsField.getText()), viewBox.isSelected()));
                updateRentalList();
            }
        });
    }

    // Δημιουργία πολυτελούς δωματίου
    private void createLuxuryRoomDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Δημιουργία πολυτελούς δωματίου");
        TextField roomNumber = new TextField();
        CheckBox jacuzziBox = new CheckBox("Υδρομασάζ");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Δωμάτιο:"), roomNumber);
        grid.addRow(1, jacuzziBox);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                currentHotel.addRental(new LuxuryRoom(roomNumber.getText(), jacuzziBox.isSelected()));
                updateRentalList();
            }
        });
    }

    // Δημιουργία αυτοκινήτου
    private void createCarDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Δημιουργία αυτοκινήτου");

        TextField plateField = new TextField();
        plateField.setPromptText("Πινακίδα");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Πινακίδα:"), plateField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                String plate = plateField.getText().trim();
                if (!plate.isEmpty()) {
                    currentHotel.addRental(new Car(plate));
                    updateRentalList();
                }
            }
        });
    }

    // Δημιουργία Scooter
    private void createScooterDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Δημιουργία Scooter");

        TextField plateField = new TextField();
        plateField.setPromptText("Πινακίδα");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Πινακίδα:"), plateField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                String plate = plateField.getText().trim();
                if (!plate.isEmpty()) {
                    currentHotel.addRental(new Scooter(plate));
                    updateRentalList();
                }
            }
        });
    }

    // Δημιουργία γουρούνας (Quad)
    private void createQuadDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Δημιουργία Γουρούνας");

        TextField plateField = new TextField();
        plateField.setPromptText("Πινακίδα");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Πινακίδα:"), plateField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                String plate = plateField.getText().trim();
                if (!plate.isEmpty()) {
                    currentHotel.addRental(new Quad(plate)); // Προσθήκη γουρούνας στο ξενοδοχείο
                    updateRentalList(); // Ενημέρωση λίστας ενοικιαζόμενων
                }
            }
        });
    }

    // Ενημέρωση λίστας ενοικιαζόμενων
    private void updateRentalList() {
        if (currentHotel != null) 
            rentalListView.getItems().setAll(currentHotel.getRentals()); // Γεμίζει τη λίστα με τα τρέχοντα ενοικιαζόμενα
    }

    // Ενημέρωση πίνακα κρατήσεων με βάση τις κρατήσεις της σημερινής ημέρας
    private void updateReservationTable() {
        if (currentHotel != null) {
            reservationData.setAll(currentHotel.findByDate(LocalDate.now()));
        }
    }

    // Προσθήκη δειγματικών ενοικιαζόμενων στο ξενοδοχείο
    private void setupSampleRentals(Hotel h, List<Rental> rentals) {
        for (Rental r : rentals) h.addRental(r);
    }

    // Απλό παράθυρο ειδοποίησης
    private void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(title); // Τίτλος παραθύρου
        a.setContentText(msg); // Κείμενο παραθύρου
        a.showAndWait();
    }
}
	
            