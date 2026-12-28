package hr.algebra.kompassgo.session;

import hr.algebra.kompassgo._interface.SessionListener;
import hr.algebra.kompassgo.model.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

// UNIT test of the Observer pattern: the listener is a Mockito mock, so we can check
// that UserSession (the subject) really calls onLogin/onLogout with the right user.
class SessionListenerMockTest {

    private final UserSession session = UserSession.getInstance();
    private final SessionListener listener = mock(SessionListener.class);
    private final User ana = new User("Ana", "Horvat", "ana@test.com", "hash");

    @AfterEach
    void tearDown() {
        session.logout();
        session.removeListener(listener);
    }

    @Test
    void sessionNotifiesTheListenerOnLoginAndLogout() {
        session.addListener(listener);
        session.addListener(listener);           // added twice, must still be notified once

        session.login(ana);
        session.logout();
        //napravi "provjeravač redoslijeda" za mock listener. Sve što se provjeri preko order mora se dogoditi tim redom.
        var order = inOrder(listener);
        order.verify(listener, times(1)).onLogin(ana);
        order.verify(listener, times(1)).onLogout(ana);
    }

    //null se ne može pretplatiti na sesiju
    @Test
    void addListenerRejectsNull() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> session.addListener(null));
    }

    @Test
    void sessionLogListenerWritesLoginAndLogoutWithoutErrors() {
        SessionLogListener logListener = new SessionLogListener();

        //asssertDoesNotThrow -> ne baca exception
        assertDoesNotThrow(() -> logListener.onLogin(ana));
        assertDoesNotThrow(() -> logListener.onLogout(ana));
    }

    @Test
    void defaultOnLogoutDoesNothing() {
        SessionListener onlyLogin = user -> { };   // lambda: implements only onLogin

        assertDoesNotThrow(() -> onlyLogin.onLogout(ana));
    }
}