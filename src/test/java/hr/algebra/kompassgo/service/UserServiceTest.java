package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo.exception.EmailAlreadyExistsException;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.Role;
import hr.algebra.kompassgo.repository.UserRepository;
import hr.algebra.kompassgo.util.DatabaseUtility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private final UserService userService = UserService.getInstance();

    @BeforeEach
    void setUp() {
        DatabaseUtility.init();
    }

    @AfterEach
    void tearDown() {
        // the in-memory DB is shared with other test classes: put the seed data back
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());
    }

    @Test
    void registerStoresHashNotPlainPassword() {
        User user = userService.register("Ivo", "Ivić", "  Ivo@Test.com ", "Secret123!");

        assertTrue(user.getId() > 0, "the database must generate the ID");
        assertEquals("ivo@test.com", user.getEmail());
        assertEquals(Role.USER, user.getRole());

        User saved = UserRepository.getInstance().findByEmail("ivo@test.com").orElseThrow();
        assertNotEquals("Secret123!", saved.getPasswordHash());
        assertTrue(saved.getPasswordHash().startsWith("$2a$"));
    }

    @Test
    void registerRejectsExistingEmail() {
        userService.register("Ivo", "Ivić", "ivo@test.com", "Secret123!");

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.register("Other", "Person", "IVO@test.com", "Another1!"));
    }

    @Test
    void authenticateChecksPassword() {
        userService.register("Ivo", "Ivić", "ivo@test.com", "Secret123!");

        Optional<User> ok = userService.authenticate("ivo@test.com", "Secret123!");
        Optional<User> wrong = userService.authenticate("ivo@test.com", "wrong");
        Optional<User> unknown = userService.authenticate("nobody@test.com", "Secret123!");

        assertTrue(ok.isPresent());
        assertTrue(wrong.isEmpty());
        assertTrue(unknown.isEmpty());
    }

    @Test
    void registerRejectsEmptyPassword() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.register("Ivo", "Ivić", "ivo@test.com", " "));
    }
}
