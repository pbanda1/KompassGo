package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.facade.AccountFacade;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.util.ViewNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

// Login screen (M1-02, SCRUM-8): checks e-mail and password through AccountFacade and opens the activities.
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;

    // Facade: login checks the password (BCrypt) and starts the UserSession in one call
    private final AccountFacade accountFacade;

    // FXMLLoader calls this one: the application uses the real database and session
    public LoginController() {
        this(AccountFacade.createDefault());
    }

    // tests pass a mock AccountFacade (dependency injection through the constructor)
    public LoginController(AccountFacade accountFacade) {
        this.accountFacade = accountFacade;
    };

    @FXML
    private void initialize() {
        hideError();
        emailField.requestFocus();
        log.info("Login screen loaded");
    }

    @FXML
    private void onLogin() {
        hideError();

        String email = emailField.getText();
        String password = passwordField.getText();
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            showError("Unesite e-mail i lozinku.");
            return;
        }

        try {
            Optional<User> user = accountFacade.login(email, password);
            if (user.isEmpty()) {
                // same message for a wrong e-mail and a wrong password: we do not reveal which accounts exist
                showError("Pogrešan e-mail ili lozinka.");
                passwordField.clear();
                passwordField.requestFocus();
                return;
            }
            ViewNavigator.show(loginButton, "activity-view");
        } catch (RepositoryException e) {
            log.error("Login failed", e);
            showError("Prijava trenutno nije moguća. Pokušajte ponovno.");
        }
    }

    @FXML
    private void onOpenRegister() {
        ViewNavigator.show(registerLink, "register-view");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}