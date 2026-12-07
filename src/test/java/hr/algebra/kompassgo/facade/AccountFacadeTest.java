package hr.algebra.kompassgo.facade;

import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.RegistrationField;
import hr.algebra.kompassgo.service.UserService;
import hr.algebra.kompassgo.session.UserSession;
import hr.algebra.kompassgo.validation.RegistrationForm;
import hr.algebra.kompassgo.validation.RegistrationValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Works without a database: the facade gets a UserService with an in-memory repository
class AccountFacadeTest {

    private final InMemoryUserRepository repository = new InMemoryUserRepository();
    private final UserSession session = UserSession.getInstance();
    private final AccountFacade facade =
            new AccountFacade(new RegistrationValidator(), new UserService(repository), session);

    @AfterEach
    void tearDown() {
        session.logout();
    }

    private static RegistrationForm validForm(String email) {
        return new RegistrationForm("Ivo", "Ivić", email, "Secret123!", "Secret123!");
    }

    @Test
    void registerSavesUserAndLogsHimIn() {
        RegistrationResult result = facade.register(validForm("Ivo@Test.com"));

        assertTrue(result.isSuccess());
        assertEquals("ivo@test.com", result.user().getEmail());
        assertTrue(repository.existsByEmail("ivo@test.com"));
        assertEquals(result.user(), session.getCurrentUser().orElseThrow());
    }

    @Test
    void registerWithInvalidFieldsSavesNothing() {
        RegistrationForm form = new RegistrationForm("", "Ivić", "not-an-email", "short", "other");

        RegistrationResult result = facade.register(form);

        assertFalse(result.isSuccess());
        assertTrue(result.errors().containsKey(RegistrationField.FIRST_NAME));
        assertTrue(result.errors().containsKey(RegistrationField.EMAIL));
        assertTrue(result.errors().containsKey(RegistrationField.PASSWORD));
        assertTrue(repository.findAll().isEmpty());
        assertFalse(session.isLoggedIn());
    }

    @Test
    void registerWithExistingEmailReturnsEmailError() {
        facade.register(validForm("ivo@test.com"));
        facade.logout();

        RegistrationResult result = facade.register(validForm("IVO@test.com"));

        assertFalse(result.isSuccess());
        assertEquals("Račun s ovim e-mailom već postoji.", result.errors().get(RegistrationField.EMAIL));
        assertFalse(session.isLoggedIn());
    }

    @Test
    void loginWithCorrectPasswordStartsSession() {
        facade.register(validForm("ivo@test.com"));
        facade.logout();

        User user = facade.login(" Ivo@Test.com ", "Secret123!").orElseThrow();

        assertEquals("ivo@test.com", user.getEmail());
        assertTrue(session.isLoggedIn());
    }

    @Test
    void loginWithWrongPasswordDoesNotStartSession() {
        facade.register(validForm("ivo@test.com"));
        facade.logout();

        assertTrue(facade.login("ivo@test.com", "wrong-password").isEmpty());
        assertTrue(facade.login("", "").isEmpty());
        assertFalse(session.isLoggedIn());
    }
}