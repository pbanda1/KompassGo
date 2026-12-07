package hr.algebra.kompassgo.session;

import hr.algebra.kompassgo._interface.SessionListener;
import hr.algebra.kompassgo.model.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserSessionTest {

    private final UserSession session = UserSession.getInstance();
    private final List<String> events = new ArrayList<>();

    // test observer: remembers what it was told
    private final SessionListener recorder = new SessionListener() {
        @Override
        public void onLogin(User user) {
            events.add("login:" + user.getEmail());
        }

        @Override
        public void onLogout(User user) {
            events.add("logout:" + user.getEmail());
        }
    };

    @AfterEach
    void tearDown() {
        // the session is shared by the whole JVM: leave it clean for other tests
        session.removeListener(recorder);
        session.logout();
    }

    @Test
    void getInstanceAlwaysReturnsTheSameObject() {
        assertSame(UserSession.getInstance(), UserSession.getInstance());
    }

    @Test
    void loginAndLogoutChangeTheCurrentUser() {
        User ivo = new User("Ivo", "Ivić", "ivo@test.com", "hash");

        session.login(ivo);
        assertTrue(session.isLoggedIn());
        assertEquals(ivo, session.getCurrentUser().orElseThrow());

        session.logout();
        assertFalse(session.isLoggedIn());
        assertTrue(session.getCurrentUser().isEmpty());
    }

    @Test
    void listenersAreNotifiedOnLoginAndLogout() {
        session.addListener(recorder);

        session.login(new User("Ivo", "Ivić", "ivo@test.com", "hash"));
        session.logout();

        assertEquals(List.of("login:ivo@test.com", "logout:ivo@test.com"), events);
    }

    @Test
    void removedListenerIsNotNotified() {
        session.addListener(recorder);
        session.removeListener(recorder);

        session.login(new User("Ivo", "Ivić", "ivo@test.com", "hash"));

        assertTrue(events.isEmpty());
    }

    @Test
    void logoutWithoutLoginDoesNotNotify() {
        session.addListener(recorder);

        session.logout();

        assertTrue(events.isEmpty());
    }

    @Test
    void loginRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> session.login(null));
    }
}