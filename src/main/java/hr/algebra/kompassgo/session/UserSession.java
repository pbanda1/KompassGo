package hr.algebra.kompassgo.session;

import hr.algebra.kompassgo._interface.SessionListener;
import hr.algebra.kompassgo.model.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;


public final class UserSession {

   //////OBSERVER//////
    private final List<SessionListener> listeners = new CopyOnWriteArrayList<>();

    private User currentUser;

    ////SINGLETON////////////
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