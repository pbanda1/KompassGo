package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.App;
import hr.algebra.kompassgo.repository.UserRepository;
import hr.algebra.kompassgo.session.UserSession;
import hr.algebra.kompassgo.util.DatabaseUtility;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

// UI INTEGRATION test, no mocks: a user registers through the screen and ends up in the H2 database.
@ExtendWith(ApplicationExtension.class)
class RegisterScreenIntegrationTest {

    @Start
    void start(Stage stage) throws IOException {
        DatabaseUtility.init();
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());
        Parent root = FXMLLoader.load(App.class.getResource("view/register-view.fxml"));
        stage.setScene(new Scene(root, 1280, 800));
        stage.show();
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().logout();
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());
    }

    @Test
    void newUserIsSavedAndLoggedIn(FxRobot robot) {
        robot.clickOn("#firstNameField").write("Ivo");
        robot.clickOn("#lastNameField").write("Ivic");
        robot.clickOn("#emailField").write("ivo@test.com");
        robot.clickOn("#passwordField").write("Secret123!");
        robot.clickOn("#repeatPasswordField").write("Secret123!");
        robot.clickOn("#registerButton");

        DialogPane dialog = robot.lookup(".dialog-pane").queryAs(DialogPane.class);
        assertEquals("Registracija uspješna. Dobrodošli, Ivo!", dialog.getContentText());
        robot.clickOn(dialog.lookupButton(ButtonType.OK));

        assertTrue(UserRepository.getInstance().existsByEmail("ivo@test.com"));
        assertEquals("ivo@test.com", UserSession.getInstance().getCurrentUser().orElseThrow().getEmail());
    }

    @Test
    void invalidFormShowsValidatorMessagesAndSavesNothing(FxRobot robot) {
        robot.clickOn("#emailField").write("not-an-email");
        robot.clickOn("#registerButton");

        assertTrue(robot.lookup("#firstNameErrorLabel").queryAs(Label.class).isVisible());
        assertTrue(robot.lookup("#emailErrorLabel").queryAs(Label.class).isVisible());
        assertFalse(UserRepository.getInstance().existsByEmail("not-an-email"));
    }
}