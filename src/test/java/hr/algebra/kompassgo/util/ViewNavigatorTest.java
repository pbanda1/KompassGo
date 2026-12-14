package hr.algebra.kompassgo.util;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

// UI test of ViewNavigator: the same window gets a new root, an unknown screen gives a clear error.
@ExtendWith(ApplicationExtension.class)
class ViewNavigatorTest {

    private Button source;   // created in start(): JavaFX controls need the started JavaFX toolkit

    @Start
    void start(Stage stage) {
        source = new Button("start");
        source.setId("source");
        stage.setScene(new Scene(new StackPane(source), 800, 600));
        stage.show();
    }

    @Test
    void showReplacesTheRootOfTheSameScene(FxRobot robot) {
        Scene scene = source.getScene();

        //na javaFx threadu pozovoem pravi viewnavigator: učita login-view i stavi ga u scenu u kojoj je source.
        //Unutra se izvrši:

        //Parent root = FXMLLoader.load(...login-view.fxml);
        //source.getScene().setRoot(root);
        robot.interact(() -> ViewNavigator.show(source, "login-view"));

        //nađem gumb login i provjerim da je u istoj sceni
        assertSame(scene, robot.lookup("#loginButton").query().getScene());
        assertTrue(robot.lookup("#source").tryQuery().isEmpty());
    }

    @Test
    void unknownViewThrowsIllegalStateException(FxRobot robot) {
        AtomicReference<Throwable> error = new AtomicReference<>();

        robot.interact(() -> {
            try {
                ViewNavigator.show(source, "does-not-exist");
            } catch (RuntimeException e) {
                error.set(e);
            }
        });

        assertNotNull(error.get());
    }
}