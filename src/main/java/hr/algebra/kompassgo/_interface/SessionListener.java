package hr.algebra.kompassgo._interface;

import hr.algebra.kompassgo.model.entity.User;

public interface SessionListener {
    void onLogin(User user);
    default void onLogout(User user) {

    }
}
