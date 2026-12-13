package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.App;
import hr.algebra.kompassgo._interface.SchedulingPreference;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.facade.AccountFacade;
import hr.algebra.kompassgo.model.entity.Activity;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.service.ActivityService;
import hr.algebra.kompassgo.service.LocationService;
import hr.algebra.kompassgo.session.UserSession;
import hr.algebra.kompassgo.util.ViewNavigator;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * M2-01 Popis aktivnosti (SCRUM-103).
 *
 * <p>Only the table lives here. "Nova aktivnost" and "Odaberi" both open
 * {@code activity-form-view.fxml} in a window of its own, as the wireframe draws it.
 *
 * <p>The "Termin" column does not format anything itself: it asks the activity's
 * {@link SchedulingPreference} to describe itself, so a fixed and a flexible activity
 * each answer in their own way.
 */
public class ActivityController {

    private static final Logger log = LoggerFactory.getLogger(ActivityController.class);

    // Ana Horvat from seedDB.sql, used while the screen is opened without logging in
    private static final int DEMO_USER_ID = 2;

    private final ActivityService service = ActivityService.createDefault();
    private final LocationService locationService = LocationService.createDefault();
    @FXML private Label userLabel ;

    @FXML private TableView<Activity> activityTable;
    @FXML private TableColumn<Activity, String> nameColumn;
    @FXML private TableColumn<Activity, String> durationColumn;
    @FXML private TableColumn<Activity, String> locationColumn;
    @FXML private TableColumn<Activity, String> scheduleColumn;
    @FXML private TableColumn<Activity, String> priorityColumn;
    @FXML private TableColumn<Activity, Void> actionColumn;
    @FXML private Label errorLabel;
    @FXML private Hyperlink logoutLink;

    private List<Location> locations = List.of();

    @FXML
    private void initialize() {

        userLabel.setText(UserSession.getInstance().getCurrentUser()
                .map(User::getFullName)
                .orElse("Demo korisnik"));
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        durationColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDurationMin() + " min"));
        locationColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(locationNameOf(cell.getValue())));
        // STRATEGY: the activity's scheduling preference describes itself
        scheduleColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(SchedulingPreference.of(cell.getValue()).describe()));
        priorityColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getPriority().getDisplayName()));
        actionColumn.setCellFactory(column -> new SelectCell());

        refreshTable();
        log.info("Activities screen loaded");
    }

    /** "Nova aktivnost": opens an empty form. */
    @FXML
    private void onNew() {
        openForm(null);
    }

    // Opens the form window; null means a new activity
    private void openForm(Activity activity) {
        hideError();
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/activity-form-view.fxml"));
            Parent root = loader.load();

            ActivityFormController form = loader.getController();
            form.init(service, locationService, locations, currentUserId(), activity);

            Stage stage = new Stage();
            stage.setTitle(activity == null ? "Nova aktivnost" : "Uredi aktivnost");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(activityTable.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            refreshTable();
        } catch (IOException e) {
            log.error("Could not open the activity form", e);
            showError("Obrazac aktivnosti nije moguće otvoriti.");
        }
    }

    private void refreshTable() {
        try {
            locations = locationService.getLocationsForUser(currentUserId());
            activityTable.setItems(
                    FXCollections.observableArrayList(service.getActivitiesForUser(currentUserId())));
            activityTable.refresh();
        } catch (RepositoryException e) {
            log.error("Could not load activities", e);
            showError("Učitavanje aktivnosti nije uspjelo.");
        }
    }

    private int currentUserId() {
        return UserSession.getInstance().getCurrentUser()
                .map(user -> user.getId())
                .orElse(DEMO_USER_ID);
    }

    private String locationNameOf(Activity activity) {
        if (activity.getLocationId() == null) {
            return "Bilo gdje";
        }
        return locations.stream()
                .filter(location -> location.getId() == activity.getLocationId())
                .map(Location::getName)
                .findFirst()
                .orElse("Bilo gdje");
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

    @FXML private void onLogout() {
        AccountFacade.createDefault().logout();
        ViewNavigator.show(logoutLink, "login-view");
    }

    // Table cell with an "Odaberi" link, as in the wireframe's "Akcija" column
    private class SelectCell extends TableCell<Activity, Void> {

        private final Hyperlink link = new Hyperlink("Odaberi");

        private SelectCell() {
            link.getStyleClass().add("link-inline");
            link.setOnAction(event -> openForm(getTableRow().getItem()));
        }

        @Override
        protected void updateItem(Void unused, boolean empty) {
            super.updateItem(unused, empty);
            setGraphic(empty || getTableRow() == null || getTableRow().getItem() == null ? null : link);
        }
    }
}