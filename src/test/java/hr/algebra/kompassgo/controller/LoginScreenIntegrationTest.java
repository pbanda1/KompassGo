package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.App;
import hr.algebra.kompassgo.session.UserSession;
import hr.algebra.kompassgo.util.DatabaseUtility;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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

// UI INTEGRATION test, no mocks: the screen exactly as in the application
// (FXMLLoader creates LoginController itself, real AccountFacade, real H2 test database).
@ExtendWith(ApplicationExtension.class)
class LoginScreenIntegrationTest {

    @Start
    void start(Stage stage) throws IOException {
        DatabaseUtility.init();
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());
        Parent root = FXMLLoader.load(App.class.getResource("view/login-view.fxml"));
        stage.setScene(new Scene(root, 1280, 800));
        stage.show();
    }

    @AfterEach
    void tearDown() {
        UserSession.getInstance().logout();
    }

    //Otvori login ekran točno kao u aplikaciji, a robot se prijavljuje kao pravi korisnik, uz pravu H2 bazu
    @Test
    void seedUserLogsInAndSeesHisNameOnTheActivityScreen(FxRobot robot) {
        robot.clickOn("#emailField").write("ana@kompassgo.com");
        robot.clickOn("#passwordField").write("Lozinka123!");
        robot.clickOn("#loginButton");

        // the login screen was replaced with the activity screen, which shows who is logged in
        assertTrue(robot.lookup("#loginButton").tryQuery().isEmpty());
        assertEquals("Ana Horvat", robot.lookup("#userLabel").queryAs(Label.class).getText());
        assertTrue(UserSession.getInstance().isLoggedIn());
    }

    @Test
    void wrongPasswordStaysOnTheLoginScreen(FxRobot robot) {
        robot.clickOn("#emailField").write("ana@kompassgo.com");
        robot.clickOn("#passwordField").write("Pogresna1!");
        robot.clickOn("#loginButton");

        assertEquals("Pogrešan e-mail ili lozinka.", robot.lookup("#errorLabel").queryAs(Label.class).getText());
        assertFalse(UserSession.getInstance().isLoggedIn());
    }

    @Test
    void registerLinkAndBackLinkSwitchScreens(FxRobot robot) {
        robot.clickOn("#registerLink");
        assertTrue(robot.lookup("#registerButton").tryQuery().isPresent());

        robot.clickOn("#loginLink");
        assertTrue(robot.lookup("#loginButton").tryQuery().isPresent());
    }
}