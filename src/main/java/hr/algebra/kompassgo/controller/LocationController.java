package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.service.LocationService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import hr.algebra.kompassgo.App;
import hr.algebra.kompassgo.service.TravelService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import hr.algebra.kompassgo.session.UserSession;

import java.io.IOException;

// M2-03 Lokacije: add, edit and delete the user's locations (SCRUM-78)
public class LocationController {

    private static final Logger log = LoggerFactory.getLogger(LocationController.class);

    // used only when nobody is logged in (screen opened directly with --start=location-view)
    private static final int DEMO_USER_ID = 2; // Ana Horvat from seedDB.sql

    private final LocationService service = LocationService.createDefault();

    // TEMPORARY (SCRUM-86): kept here so its address cache lives as long as this screen
    private final TravelService travelService = TravelService.createDefault();

    @FXML private TableView<Location> locationTable;
    @FXML private TableColumn<Location, String> nameColumn;
    @FXML private TableColumn<Location, String> addressColumn;
    @FXML private TableColumn<Location, Void> actionColumn;

    @FXML private Label formTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField addressField;
    @FXML private Label errorLabel;
    @FXML private Button deleteButton;
    @FXML private Button cancelButton;

    private Location selected; // null while adding a new location

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        addressColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAddress()));
        actionColumn.setCellFactory(column -> new SelectCell());

        refreshTable();
        log.info("Locations screen loaded");
    }

    @FXML
    private void onSave() {
        hideError();
        try {
            if (selected == null) {
                service.addLocation(currentUserId(), nameField.getText(), addressField.getText());
            } else {
                service.updateLocation(new Location(selected.getId(), currentUserId(),
                        nameField.getText(), addressField.getText()));
            }
            refreshTable();
        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (RepositoryException e) {
            showError("Spremanje nije uspjelo. Pokušaj ponovno.");
        }
    }

    @FXML
    private void onDelete() {
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Obrisati lokaciju \"" + selected.getName() + "\"? Aktivnosti na toj lokaciji ostat će bez lokacije.",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.setTitle("Brisanje lokacije");

        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                service.deleteLocation(selected.getId());
                refreshTable();
            } catch (RepositoryException e) {
                showError("Brisanje nije uspjelo. Pokušaj ponovno.");
            }
        }
    }

    @FXML
    private void onCancel() {
        clearForm();
    }


    // TEMPORARY (SCRUM-86): opens the travel time demo dialog
    @FXML
    private void onOpenTravel() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/travel-view.fxml"));
            Parent root = loader.load();
            TravelController controller = loader.getController();
            controller.init(service.getLocationsForUser(currentUserId()), travelService);

            Stage stage = new Stage();
            stage.setTitle("Vrijeme putovanja");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(locationTable.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            log.error("Could not open the travel dialog", e);
            showError("Prozor za putovanje nije moguće otvoriti.");
        }
    }

    private void refreshTable() {
        locationTable.setItems(FXCollections.observableArrayList(service.getLocationsForUser(currentUserId())));
        locationTable.refresh();
        clearForm();
    }

    // The logged-in user (SCRUM-104), or the demo user when nobody is logged in
    private int currentUserId() {
        return UserSession.getInstance().getCurrentUser()
                .map(user -> user.getId())
                .orElse(DEMO_USER_ID);
    }

    // "Odaberi" in a row: load that location into the form for editing
    private void select(Location location) {
        selected = location;
        locationTable.getSelectionModel().select(location);
        formTitleLabel.setText("Uredi lokaciju");
        nameField.setText(location.getName());
        addressField.setText(location.getAddress() == null ? "" : location.getAddress());
        setEditButtonsVisible(true);
        hideError();
        nameField.requestFocus();
    }

    private void clearForm() {
        selected = null;
        locationTable.getSelectionModel().clearSelection();
        formTitleLabel.setText("Nova lokacija");
        nameField.clear();
        addressField.clear();
        setEditButtonsVisible(false);
        hideError();
    }

    private void setEditButtonsVisible(boolean visible) {
        deleteButton.setVisible(visible);
        deleteButton.setManaged(visible);
        cancelButton.setVisible(visible);
        cancelButton.setManaged(visible);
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

    // Table cell with an "Odaberi" link, as in the wireframe's "Akcija" column
    private class SelectCell extends TableCell<Location, Void> {

        private final Hyperlink link = new Hyperlink("Odaberi");

        SelectCell() {
            link.getStyleClass().add("link-inline");
            link.setOnAction(event -> select(getTableView().getItems().get(getIndex())));
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : link);
        }
    }
}