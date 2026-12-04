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

// M2-03 Lokacije: add, edit and delete the user's locations (SCRUM-78)
public class LocationController {

    private static final Logger log = LoggerFactory.getLogger(LocationController.class);

    // TODO: replace with the signed-in user once login exists
    private static final int CURRENT_USER_ID = 2; // Ana Horvat from seedDB.sql

    private final LocationService service = LocationService.createDefault();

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
                service.addLocation(CURRENT_USER_ID, nameField.getText(), addressField.getText());
            } else {
                service.updateLocation(new Location(selected.getId(), CURRENT_USER_ID,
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

    private void refreshTable() {
        locationTable.setItems(FXCollections.observableArrayList(service.getLocationsForUser(CURRENT_USER_ID)));
        locationTable.refresh();
        clearForm();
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