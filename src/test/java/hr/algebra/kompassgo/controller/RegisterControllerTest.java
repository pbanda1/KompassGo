package hr.algebra.kompassgo.controller;

import hr.algebra.kompassgo.App;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.facade.AccountFacade;
import hr.algebra.kompassgo.facade.RegistrationResult;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.RegistrationField;
import hr.algebra.kompassgo.util.ViewNavigator;
import hr.algebra.kompassgo.validation.RegistrationForm;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

// UI UNIT test (TestFX + Mockito): real register-view.fxml and RegisterController, mock AccountFacade.
//extend ->  prije svakog testa pusti ekstenziju da odradi svoj posao
@ExtendWith(ApplicationExtension.class)
class RegisterControllerTest {

    private final AccountFacade facade = mock(AccountFacade.class);

    @Start
    void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/register-view.fxml"));
        loader.setControllerFactory(type -> new RegisterController(facade));
        Parent root = loader.load();
        stage.setScene(new Scene(root, 900, 800));
        stage.show();
    }

    private void fillForm(FxRobot robot) {
        robot.clickOn("#firstNameField").write("Ivo");
        robot.clickOn("#lastNameField").write("Ivić");
        robot.clickOn("#emailField").write("ivo@test.com");
        robot.clickOn("#passwordField").write("Secret123!");
        robot.clickOn("#repeatPasswordField").write("Secret123!");
    }

    //nađe label na ekranu i vrati tekst koji u njemu piše.
    private static String textOf(FxRobot robot, String query) {
        return robot.lookup(query).queryAs(Label.class).getText();
    }

    //gledam je li kontroleru predajem točno ono što je korisnik upisao
    //greške koje Facade vrati prikazujem ispod pravih polja
    @Test
    void formIsPassedToTheFacadeAndErrorsAreShownUnderTheFields(FxRobot robot) {
        //kad god pozovem facade.register vrati NEUSPJEH!

        when(facade.register(any())).thenReturn(RegistrationResult.failure(Map.of(
                RegistrationField.EMAIL, "Račun s ovim e-mailom već postoji.",
                RegistrationField.PASSWORD, "Lozinka je preslaba.")));
        fillForm(robot);

        robot.clickOn("#registerButton");

        ArgumentCaptor<RegistrationForm> form = ArgumentCaptor.forClass(RegistrationForm.class);
        verify(facade).register(form.capture());
        assertEquals(new RegistrationForm("Ivo", "Ivić", "ivo@test.com", "Secret123!", "Secret123!"), form.getValue());
                                                                    //tu se pokazuje funkcija textOf
        assertEquals("Račun s ovim e-mailom već postoji.", textOf(robot, "#emailErrorLabel"));
        assertEquals("Lozinka je preslaba.", textOf(robot, "#passwordErrorLabel"));
        assertFalse(robot.lookup("#firstNameErrorLabel").queryAs(Label.class).isVisible());
        // what the user typed stays in the form
        assertEquals("ivo@test.com", robot.lookup("#emailField").queryAs(TextField.class).getText());
    }

    @Test
    void successfulRegistrationShowsWelcomeAndClearsTheForm(FxRobot robot) {
        when(facade.register(any())).thenReturn(
                RegistrationResult.success(new User("Ivo", "Ivić", "ivo@test.com", "hash")));
        fillForm(robot);

        robot.clickOn("#registerButton");

        DialogPane dialog = robot.lookup(".dialog-pane").queryAs(DialogPane.class);
        assertEquals("Registracija uspješna. Dobrodošli, Ivo!", dialog.getContentText());
        robot.clickOn(dialog.lookupButton(javafx.scene.control.ButtonType.OK));

        assertEquals("", robot.lookup("#firstNameField").queryAs(TextField.class).getText());
        assertEquals("", robot.lookup("#emailField").queryAs(TextField.class).getText());
    }

    @Test
    void databaseErrorShowsAnErrorDialog(FxRobot robot) {
        when(facade.register(any())).thenThrow(new RepositoryException("database down"));
        fillForm(robot);

        robot.clickOn("#registerButton");

        DialogPane dialog = robot.lookup(".dialog-pane").queryAs(DialogPane.class);
        assertEquals("Registracija nije uspjela. Pokušajte ponovno.", dialog.getContentText());
        robot.clickOn(dialog.lookupButton(javafx.scene.control.ButtonType.OK));
    }

    @Test
    void loginLinkOpensTheLoginScreen(FxRobot robot) {
        robot.interact(() -> {
            try (MockedStatic<ViewNavigator> navigator = mockStatic(ViewNavigator.class)) {
                robot.lookup("#loginLink").queryAs(javafx.scene.control.Hyperlink.class).fire();
                navigator.verify(() -> ViewNavigator.show(any(), eq("login-view")));
            }
        });
    }
}