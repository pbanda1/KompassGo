package hr.algebra.kompassgo.facade;

import hr.algebra.kompassgo.exception.EmailAlreadyExistsException;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.RegistrationField;
import hr.algebra.kompassgo.service.UserService;
import hr.algebra.kompassgo.session.UserSession;
import hr.algebra.kompassgo.validation.RegistrationForm;
import hr.algebra.kompassgo.validation.RegistrationValidator;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;



public final class AccountFacade {

    private final RegistrationValidator validator;
    private final UserService userService;
    private final UserSession session;

    public AccountFacade(RegistrationValidator validator, UserService userService, UserSession session) {
        if (validator == null || userService == null || session == null) {
            throw new IllegalArgumentException("AccountFacade dependencies must not be null");
        }
        this.validator = validator;
        this.userService = userService;
        this.session = session;
    }

    // the application uses the real database and the shared session
    public static AccountFacade createDefault() {
        return new AccountFacade(new RegistrationValidator(), UserService.getInstance(), UserSession.getInstance());
    }

    // validates, saves and logs the user in; a RepositoryException (database down) is left to the caller
    public RegistrationResult register(RegistrationForm form) {
        Map<RegistrationField, String> errors = validator.validate(form);
        if (!errors.isEmpty()) {
            return RegistrationResult.failure(errors);
        }

        try {
            User user = userService.register(form.firstName(), form.lastName(), form.email(), form.password());
            /// NOTIFIKACIJA /////////
            session.login(user);
            /// VRAĆAM RECORD /////////
            return RegistrationResult.success(user);
        } catch (EmailAlreadyExistsException e) {
            return RegistrationResult.failure(Map.of(RegistrationField.EMAIL, "Račun s ovim e-mailom već postoji."));
        }
    }

    // checks the e-mail and password and, if they match, starts the session
    public Optional<User> login(String email, String plainPassword) {
        if (email == null || email.isBlank() || plainPassword == null || plainPassword.isEmpty()) {
            return Optional.empty();
        }
        Optional<User> user = userService.authenticate(email.trim().toLowerCase(Locale.ROOT), plainPassword);
        user.ifPresent(session::login);
        return user;
    }

    public void logout() {
        session.logout();
    }

    public Optional<User> getCurrentUser() {
        return session.getCurrentUser();
    }
}