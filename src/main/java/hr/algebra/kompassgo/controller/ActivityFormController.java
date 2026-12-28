package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.App;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Activity;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.model.enums.Priority;
import hr.algebra.kompassgo.service.ActivityService;
import hr.algebra.kompassgo.service.LocationService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * The activity form: M2-02 (naziv, trajanje, lokacija), M2-04 (kada se smije izvrsiti)
 * and M2-05 (prioritet, rok, obveznost) in one window (SCRUM-103).
 *
 * <p>Opened by {@link ActivityController}, which hands it everything it needs through
 * {@link #init}. Nothing is looked up statically, so the form can be opened with a fake
 * service in a test.
 */
public class ActivityFormController {

    private static final Logger log = LoggerFactory.getLogger(ActivityFormController.class);

    private ActivityService service;
    private LocationService locationService;
    private int userId;
    private Activity existing; // null while adding a new activity

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField durationField;
    @FXML private ComboBox<Location> locationComboBox;
    @FXML private ComboBox<Priority> priorityComboBox;
    @FXML private RadioButton fixedRadio;
    @FXML private RadioButton flexibleRadio;
    @FXML private HBox fixedTimeBox;
    @FXML private DatePicker startDatePicker;
    @FXML private TextField startTimeField;
    @FXML private DatePicker deadlinePicker;
    @FXML private CheckBox mandatoryCheckBox;
    @FXML private Hyperlink newLocationLink;
    @FXML private Label errorLabel;
    @FXML private Button deleteButton;

    @FXML
    private void initialize() {
        priorityComboBox.setItems(FXCollections.observableArrayList(Priority.values()));
        priorityComboBox.setValue(Priority.MEDIUM);
        locationComboBox.setCellFactory(list -> new LocationCell());
        locationComboBox.setButtonCell(new LocationCell());

        // The date and time fields only matter for a fixed activity
        fixedTimeBox.disableProperty().bind(fixedRadio.selectedProperty().not());
    }

    /**
     * Called by the list screen right after loading the form.
     *
     * @param activity the activity being edited, or null when adding a new one
     */
    public void init(ActivityService service, LocationService locationService,
                     List<Location> locations, int userId, Activity activity) {
        this.service = service;
        this.locationService = locationService;
        this.userId = userId;
        this.existing = activity;

        List<Location> items = fillLocations(locations);

        if (activity == null) {
            formTitleLabel.setText("Nova aktivnost");
            return;
        }

        formTitleLabel.setText("Uredi aktivnost");
        nameField.setText(activity.getName());
        durationField.setText(String.valueOf(activity.getDurationMin()));
        priorityComboBox.setValue(activity.getPriority());
        mandatoryCheckBox.setSelected(!activity.isOptional());
        deadlinePicker.setValue(activity.getDeadline());

        locationComboBox.setValue(items.stream()
                .filter(location -> location != null && activity.getLocationId() != null
                        && location.getId() == activity.getLocationId())
                .findFirst()
                .orElse(null));

        if (activity.isFixed() && activity.getStartTime() != null) {
            fixedRadio.setSelected(true);
            startDatePicker.setValue(activity.getStartTime().toLocalDate());
            startTimeField.setText(activity.getStartTime().toLocalTime().toString());
        } else {
            flexibleRadio.setSelected(true);
        }

        deleteButton.setVisible(true);
        deleteButton.setManaged(true);
    }

    @FXML
    private void onSave() {
        hideError();
        try {
            Activity activity = buildFromForm();
            if (existing == null) {
                service.add(activity);
            } else {
                service.update(activity);
            }
            close();
        } catch (NumberFormatException e) {
            showError("Trajanje mora biti cijeli broj minuta.");
        } catch (DateTimeParseException e) {
            showError("Vrijeme upiši u obliku 08:00.");
        } catch (IllegalStateException | ValidationException e) {
            showError(e.getMessage());
        } catch (RepositoryException e) {
            log.error("Could not save the activity", e);
            showError("Spremanje nije uspjelo. Pokušaj ponovno.");
        }
    }

    @FXML
    private void onDelete() {
        if (existing == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Obrisati aktivnost \"" + existing.getName() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.setTitle("Brisanje aktivnosti");

        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                service.delete(existing.getId());
                close();
            } catch (RepositoryException e) {
                log.error("Could not delete the activity", e);
                showError("Brisanje nije uspjelo. Pokušaj ponovno.");
            }
        }
    }

    @FXML
    private void onCancel() {
        close();
    }

    /**
     * M2-02 "Lokacija nije na popisu? Dodaj novu lokaciju": opens the locations screen
     * in a window of its own, so the user does not lose what is already typed here.
     * The dropdown is refilled when that window closes, and the selection is kept.
     */
    @FXML
    private void onAddLocation() {
        hideError();
        Location chosen = locationComboBox.getValue();
        try {
            Parent root = FXMLLoader.load(App.class.getResource("view/location-view.fxml"));

            Stage stage = new Stage();
            stage.setTitle("Lokacije");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(nameField.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            List<Location> refreshed = fillLocations(locationService.getLocationsForUser(userId));
            if (chosen != null) {
                locationComboBox.setValue(refreshed.stream()
                        .filter(location -> location != null && location.getId() == chosen.getId())
                        .findFirst()
                        .orElse(null));
            }
        } catch (IOException e) {
            log.error("Could not open the locations screen", e);
            showError("Ekran lokacija nije moguće otvoriti.");
        } catch (RepositoryException e) {
            log.error("Could not reload locations", e);
            showError("Učitavanje lokacija nije uspjelo.");
        }
    }

    // Puts "Bilo gdje" first, then the user's locations; returns the list it put in
    private List<Location> fillLocations(List<Location> locations) {
        List<Location> items = new ArrayList<>();
        items.add(null);
        items.addAll(locations);
        locationComboBox.setItems(FXCollections.observableArrayList(items));
        return items;
    }

    // BUILDER: the form fills in the steps, build() refuses an incomplete activity
    private Activity buildFromForm() {
        Activity.Builder builder = Activity.builder()
                .forUser(userId)
                .named(nameField.getText())
                .lasting(parseDuration(durationField.getText()))
                .withPriority(priorityComboBox.getValue())
                .optional(!mandatoryCheckBox.isSelected())
                .until(deadlinePicker.getValue());

        Location location = locationComboBox.getValue();
        if (location != null) {
            builder.at(location.getId());
        }
        if (fixedRadio.isSelected()) {
            builder.startingAt(readStartTime());
        }
        if (existing != null) {
            builder.withId(existing.getId());
        }
        return builder.build();
    }

    private int parseDuration(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Trajanje je obavezno.");
        }
        return Integer.parseInt(text.trim());
    }

    private LocalDateTime readStartTime() {
        LocalDate date = startDatePicker.getValue();
        String time = startTimeField.getText();
        if (date == null || time == null || time.isBlank()) {
            throw new IllegalStateException("Fiksna aktivnost treba datum i vrijeme početka.");
        }
        return LocalDateTime.of(date, LocalTime.parse(time.trim()));
    }

    private void close() {
        if (nameField.getScene().getWindow() instanceof Stage stage) {
            stage.close();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    // Shows "Bilo gdje" for the empty entry instead of a blank row
    private static class LocationCell extends ListCell<Location> {
        @Override
        protected void updateItem(Location location, boolean empty) {
            super.updateItem(location, empty);
            setText(empty ? null : (location == null ? "Bilo gdje" : location.getName()));
        }
    }
}