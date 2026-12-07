package hr.algebra.kompassgo.session;

import hr.algebra.kompassgo._interface.SessionListener;
import hr.algebra.kompassgo.model.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Concrete observer: writes every login and logout to the log (audit trail).
// New reactions to login (e.g. loading the user's locations, opening the main screen)
// are new listeners, and UserSession does not change.
public class SessionLogListener implements SessionListener {

    private static final Logger log = LoggerFactory.getLogger(SessionLogListener.class);

    @Override
    public void onLogin(User user) {
        log.info("User logged in: {} ({})", user.getEmail(), user.getRole());
    }

    @Override
    public void onLogout(User user) {
        log.info("User logged out: {}", user.getEmail());
    }
}