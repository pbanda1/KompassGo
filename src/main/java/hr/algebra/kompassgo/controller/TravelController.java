package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.exception.TravelServiceException;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.model.enums.TravelMode;
import hr.algebra.kompassgo.model.value.TravelEstimate;
import hr.algebra.kompassgo.service.TravelService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

// TEMPORARY demo dialog (SCRUM-86): shows TravelService working in the app.
// Remove it, together with travel-view.fxml and the button on the Lokacije screen,
// once the schedule generator (E3) uses TravelService.
public class TravelController {

    private static final Logger log = LoggerFactory.getLogger(TravelController.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("H:mm");

    @FXML private ComboBox<Location> fromCombo;
    @FXML private ComboBox<Location> toCombo;
    @FXML private ComboBox<TravelMode> modeCombo;
    @FXML private TextField departureField;
    @FXML private Button calculateButton;
    @FXML private Label resultLabel;
    @FXML private Label errorLabel;

    private TravelService travelService;

    @FXML
    private void initialize() {
        modeCombo.getItems().setAll(TravelMode.values());
        modeCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(TravelMode mode) {
                return mode == null ? "" : croatianName(mode);
            }

            @Override
            public TravelMode fromString(String text) {
                return null; // the combo box is not editable
            }
        });
        modeCombo.setValue(TravelMode.PUBLIC_TRANSPORT);
    }

    // Called by the screen that opens the dialog: the user's locations and the service to use
    public void init(List<Location> locations, TravelService travelService) {
        this.travelService = travelService;
        fromCombo.getItems().setAll(locations);
        toCombo.getItems().setAll(locations);
    }

    @FXML
    private void onCalculate() {
        hide(resultLabel);
        hide(errorLabel);

        Location from = fromCombo.getValue();
        Location to = toCombo.getValue();
        TravelMode mode = modeCombo.getValue();

        if (from != null && to != null && from.getId() == to.getId()) {
            showError("Odaberi dvije različite lokacije.");
            return;
        }

        LocalDateTime departure;
        try {
            departure = parseDeparture(departureField.getText());
        } catch (DateTimeParseException e) {
            showError("Vrijeme polaska upiši kao npr. 14:00.");
            return;
        }

        // The first search for an address goes to the internet, so it runs in the background
        // and the window does not freeze
        Task<TravelEstimate> task = new Task<>() {
            @Override
            protected TravelEstimate call() {
                return travelService.estimate(from, to, mode, departure);
            }
        };
        task.setOnSucceeded(event -> {
            calculateButton.setDisable(false);
            showResult(task.getValue());
        });
        task.setOnFailed(event -> {
            calculateButton.setDisable(false);
            showError(messageFor(task.getException()));
        });

        calculateButton.setDisable(true);
        Thread thread = new Thread(task, "travel-estimate");
        thread.setDaemon(true);
        thread.start();
    }

    private void showResult(TravelEstimate estimate) {
        String text = String.format(Locale.of("hr"), "%.1f km · ~%d min",
                estimate.getDistanceKm(), estimate.getMinutes());
        if (estimate.getArrival() != null) {
            text += " · dolazak u " + estimate.getArrival().format(TIME);
        }
        resultLabel.setText(text);
        show(resultLabel);
    }

    // User mistakes and service errors already have a message for the user
    private String messageFor(Throwable error) {
        if (error instanceof ValidationException || error instanceof TravelServiceException) {
            return error.getMessage();
        }
        log.error("Travel estimate failed", error);
        return "Procjenu nije moguće izračunati.";
    }

    // Empty = no departure time; otherwise today at the given time
    private LocalDateTime parseDeparture(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return LocalDate.now().atTime(LocalTime.parse(text.trim(), TIME));
    }

    private String croatianName(TravelMode mode) {
        return switch (mode) {
            case WALKING -> "Pješice";
            case BICYCLE -> "Bicikl";
            case PUBLIC_TRANSPORT -> "Javni prijevoz";
            case CAR -> "Auto";
        };
    }

    private void showError(String message) {
        errorLabel.setText(message);
        show(errorLabel);
    }

    private void show(Label label) {
        label.setVisible(true);
        label.setManaged(true);
        label.getScene().getWindow().sizeToScene();
    }

    private void hide(Label label) {
        label.setVisible(false);
        label.setManaged(false);
    }
}