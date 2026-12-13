package hr.algebra.kompassgo.util;

import hr.algebra.kompassgo.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

// Switches the screen inside the same window (login -> activities, register <-> login, logout -> login).
// The window and its size stay the same, only the content (scene root) is replaced.
public final class ViewNavigator {

    private static final Logger log = LoggerFactory.getLogger(ViewNavigator.class);

    private ViewNavigator() {
    }

    // source: any control on the current screen (e.g. the button that was clicked)
    // viewName: FXML file name without extension, e.g. "login-view"
    public static void show(Node source, String viewName) {
        try {
            Parent root = FXMLLoader.load(App.class.getResource("view/" + viewName + ".fxml"));
            source.getScene().setRoot(root);
            log.info("Opened {}", viewName);
        } catch (IOException e) {
            log.error("Could not open {}", viewName, e);
            throw new IllegalStateException("Screen " + viewName + " could not be opened", e);
        }
    }
}