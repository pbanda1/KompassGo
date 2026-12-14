package hr.algebra.kompassgo.facade;

import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.repository.UserRepository;
import hr.algebra.kompassgo.session.UserSession;
import hr.algebra.kompassgo.util.DatabaseUtility;
import hr.algebra.kompassgo.validation.RegistrationForm;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

// INTEGRATION test, no mocks: the whole chain
// AccountFacade -> RegistrationValidator -> UserService -> UserRepository -> H2 -> UserSession.
class AccountFacadeIntegrationTest {

    private final AccountFacade facade = AccountFacade.createDefault();
    private final UserSession session = UserSession.getInstance();

    @BeforeEach
    void setUp() {
        DatabaseUtility.init();
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());
    }

    @AfterEach
    void tearDown() {
        session.logout();
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());
    }

    @Test
    void seedUserCanLogIn() {
        Optional<User> user = facade.login("ana@kompassgo.com", "Lozinka123!");

        assertTrue(user.isPresent());
        assertEquals("Ana Horvat", session.getCurrentUser().orElseThrow().getFullName());
    }

    @Test
    void wrongPasswordDoesNotLogIn() {
        assertTrue(facade.login("ana@kompassgo.com", "Pogresna1!").isEmpty());
        assertFalse(session.isLoggedIn());
    }

    @Test
    void registeredUserIsStoredAndCanLogInAgain() {
        RegistrationResult result = facade.register(
                new RegistrationForm("Ivo", "Ivić", "ivo@test.com", "Secret123!", "Secret123!"));
        facade.logout();

        assertTrue(result.isSuccess());
        assertTrue(UserRepository.getInstance().existsByEmail("ivo@test.com"));
        assertTrue(facade.login("IVO@test.com", "Secret123!").isPresent());
    }

    @Test
    void registeringASeedEmailAgainFails() {
        RegistrationResult result = facade.register(
                new RegistrationForm("Ana", "Horvat", "ana@kompassgo.com", "Secret123!", "Secret123!"));

        assertFalse(result.isSuccess());
        assertFalse(session.isLoggedIn());
    }
}