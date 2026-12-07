package hr.algebra.kompassgo.session;

import hr.algebra.kompassgo._interface.SessionListener;
import hr.algebra.kompassgo.model.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

// Remembers who is logged in (SCRUM-8).
//
// Singleton (creational pattern): the whole application must see the same logged-in user.
// If every screen kept its own copy, one screen would still show the old user after logout.
//
// Observer (behavioral pattern): this class is the "subject". It keeps a list of SessionListener
// observers and notifies them on login and logout, so it does not call screens or services directly.
public final class UserSession {

   //////OBSERVER//////
    private final List<SessionListener> listeners = new CopyOnWriteArrayList<>();

    private User currentUser;


    private UserSession() {
    }

    private static final class Holder {
        private static final UserSession INSTANCE = new UserSession();
    }

    public static UserSession getInstance() {
        return Holder.INSTANCE;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }


    ///OBAJEŠTAVANJE//////
    public void login(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }
        currentUser = user;
        listeners.forEach(listener -> listener.onLogin(user));
    }

    public void logout() {
        if (currentUser == null) {
            return;
        }
        User previousUser = currentUser;
        currentUser = null;
        listeners.forEach(listener -> listener.onLogout(previousUser));
    }

    ////PRIJAVA//////
    public void addListener(SessionListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("listener must not be null");
        }
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(SessionListener listener) {
        listeners.remove(listener);
    }
}