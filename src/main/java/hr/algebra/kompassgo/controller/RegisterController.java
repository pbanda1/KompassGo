package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.exception.EmailAlreadyExistsException;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.facade.AccountFacade;
import hr.algebra.kompassgo.facade.RegistrationResult;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.service.UserService;
import hr.algebra.kompassgo.util.ViewNavigator;
import hr.algebra.kompassgo.validation.RegistrationForm;
import hr.algebra.kompassgo.validation.RegistrationValidator;
import hr.algebra.kompassgo.model.enums.RegistrationField;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumMap;
import java.util.Map;

// Registration screen (M1-01): validates the form (SCRUM-10) and saves the user through UserService (SCRUM-88).
public class RegisterController {

    private static final Logger log = LoggerFactory.getLogger(RegisterController.class);

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField repeatPasswordField;

    @FXML private Label firstNameErrorLabel;
    @FXML private Label lastNameErrorLabel;
    @FXML private Label emailErrorLabel;
    @FXML private Label passwordErrorLabel;
    @FXML private Label repeatPasswordErrorLabel;

    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;

    private final AccountFacade accountFacade;

    // FXMLLoader calls this one: the application uses the real database and session
    public RegisterController() {
        this(AccountFacade.createDefault());
    }

    // tests pass a mock AccountFacade (dependency injection through the constructor)
    public RegisterController(AccountFacade accountFacade) {
        this.accountFacade = accountFacade;
    }

    // which label shows the message for which field
    private final Map<RegistrationField, Label> errorLabels = new EnumMap<>(RegistrationField.class);

    @FXML
    private void initialize() {
        errorLabels.put(RegistrationField.FIRST_NAME, firstNameErrorLabel);
        errorLabels.put(RegistrationField.LAST_NAME, lastNameErrorLabel);
        errorLabels.put(RegistrationField.EMAIL, emailErrorLabel);
        errorLabels.put(RegistrationField.PASSWORD, passwordErrorLabel);
        errorLabels.put(RegistrationField.REPEAT_PASSWORD, repeatPasswordErrorLabel);

        firstNameField.requestFocus();
        log.info("Registration screen loaded");
    }

    @FXML
    private void onRegister() {
        clearErrors();

        RegistrationForm form = new RegistrationForm(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                passwordField.getText(),
                repeatPasswordField.getText());

        try {
            RegistrationResult result = accountFacade.register(form);
            if (!result.isSuccess()) {
                // show every message under its field, keep what the user typed
                result.errors().forEach(this::showError);
                return;
            }
            showInfo("Registracija uspješna. Dobrodošli, " + result.user().getFirstName() + "!");
            clearForm();
        } catch (RepositoryException e) {
            log.error("Registration failed", e);
            showAlert(Alert.AlertType.ERROR, "Registracija nije uspjela. Pokušajte ponovno.");
        }
    }

    @FXML private void onOpenLogin() {
        ViewNavigator.show(loginLink, "login-view");
    }

    private void showError(RegistrationField field, String message) {
        Label label = errorLabels.get(field);
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
    }

    private void clearErrors() {
        errorLabels.values().forEach(label -> {
            label.setText("");
            label.setVisible(false);
            label.setManaged(false);
        });
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        passwordField.clear();
        repeatPasswordField.clear();
        firstNameField.requestFocus();
    }

    private void showInfo(String message) {
        showAlert(Alert.AlertType.INFORMATION, message);
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}