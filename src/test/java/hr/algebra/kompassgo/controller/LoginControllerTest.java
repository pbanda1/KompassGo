package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.App;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.facade.AccountFacade;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.util.ViewNavigator;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

// UI UNIT test (TestFX + Mockito): the real login-view.fxml and the real LoginController,
// but AccountFacade is a mock. The test checks only what the screen does with the facade's answer.
@ExtendWith(ApplicationExtension.class)
class LoginControllerTest {

    private final AccountFacade facade = mock(AccountFacade.class);

    @Start
    void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/login-view.fxml"));
        // instead of new LoginController() (real database) the loader creates the controller with the mock
        loader.setControllerFactory(type -> new LoginController(facade));
        Parent root = loader.load();
        stage.setScene(new Scene(root, 800, 600));
        stage.show();
    }

    @Test
    void emptyFieldsShowAMessageAndDoNotCallTheFacade(FxRobot robot) {
        robot.clickOn("#loginButton");

        Label error = robot.lookup("#errorLabel").queryAs(Label.class);
        assertTrue(error.isVisible());
        //error.getText() -> poruka korisniku u crvenom lavelu
        assertEquals("Unesite e-mail i lozinku.", error.getText());
        verifyNoInteractions(facade);
    }

    @Test
    void wrongPasswordShowsAMessageAndClearsThePassword(FxRobot robot) {
        when(facade.login(anyString(), anyString())).thenReturn(Optional.empty());
        //kad god pozovem vrati da prijava nije uspjela
        robot.clickOn("#emailField").write("ana@kompassgo.com");
        robot.clickOn("#passwordField").write("Pogresna1!");
        robot.clickOn("#loginButton");

        verify(facade).login("ana@kompassgo.com", "Pogresna1!");
        assertEquals("Pogrešan e-mail ili lozinka.", robot.lookup("#errorLabel").queryAs(Label.class).getText());
        assertEquals("", robot.lookup("#passwordField").queryAs(PasswordField.class).getText());
    }

    @Test
    void databaseErrorShowsAFriendlyMessage(FxRobot robot) {
        //kad god te pozovem vrati database down
        when(facade.login(anyString(), anyString())).thenThrow(new RepositoryException("database down"));

        robot.clickOn("#emailField").write("ana@kompassgo.com");
        robot.clickOn("#passwordField").write("Lozinka123!");
        robot.clickOn("#loginButton");

        assertEquals("Prijava trenutno nije moguća. Pokušajte ponovno.",
                robot.lookup("#errorLabel").queryAs(Label.class).getText());
    }

    @Test
    void successfulLoginOpensTheActivityScreen(FxRobot robot) {
        User ana = new User("Ana", "Horvat", "ana@kompassgo.com", "hash");
        when(facade.login("ana@kompassgo.com", "Lozinka123!")).thenReturn(Optional.of(ana));
        //thenReturn(Optional.of(ana)) ili vrati Anu ili nema korisnika prijava nije uspjela
        robot.clickOn("#emailField").write("ana@kompassgo.com");
        robot.clickOn("#passwordField").write("Lozinka123!");

        // ViewNavigator is static and would load the real activity screen (database).
        // mockStatic works only on the thread that created it, so it is created on the JavaFX thread
        // and the button is fired there too.
        robot.interact(() -> {
            //izvrši kod unutra na JavaFX niti (ona koja crta ekran i obrađuje klikove).
            try (MockedStatic<ViewNavigator> navigator = mockStatic(ViewNavigator.class)) {
                robot.lookup("#loginButton").queryButton().fire();
                //provjeri da je show pozvan, s bilo kojim gumbom kao prvim argumentom.
                navigator.verify(() -> ViewNavigator.show(any(), eq("activity-view")));
            }
        });
    }

    @Test
    void registerLinkOpensTheRegistrationScreen(FxRobot robot) {
        robot.interact(() -> {
            try (MockedStatic<ViewNavigator> navigator = mockStatic(ViewNavigator.class)) {
                robot.lookup("#registerLink").queryAs(javafx.scene.control.Hyperlink.class).fire();
                navigator.verify(() -> ViewNavigator.show(any(), eq("register-view")));
            }
        });
    }
}