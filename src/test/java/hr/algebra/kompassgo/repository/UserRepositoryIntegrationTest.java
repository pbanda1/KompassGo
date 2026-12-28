package hr.algebra.kompassgo.repository;

import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.Role;
import hr.algebra.kompassgo.model.enums.TravelMode;
import hr.algebra.kompassgo.util.DatabaseUtility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// INTEGRATION test, no mocks: real UserRepository + real SQL + real H2 database.
// The test configuration (src/test/resources/.../app-config.xml) points to jdbc:h2:mem:test,
// so the tests never touch the real data/raspored database.
class UserRepositoryIntegrationTest {

    private final UserRepository repository = UserRepository.getInstance();

    @BeforeEach
    void setUp() {
        DatabaseUtility.init();
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());   // always start from the 3 seed users
    }

    @AfterEach
    void tearDown() {
        DatabaseUtility.resetDatabase(DatabaseUtility.getConnection());
    }

    @Test
    void findAllReturnsSeedUsersSortedByLastName() {
        List<User> users = repository.findAll();

        assertEquals(3, users.size());
        assertEquals(List.of("Horvat", "Kovač", "System"),
                users.stream().map(User::getLastName).toList());
    }

    @Test
    void findByEmailIgnoresCaseAndSpaces() {
        User ana = repository.findByEmail("  ANA@kompassgo.com ").orElseThrow();

        assertEquals("Ana", ana.getFirstName());
        assertEquals(Role.USER, ana.getRole());
        assertEquals(TravelMode.BICYCLE, ana.getTravelMode());
        assertNotNull(ana.getCreatedAt());
    }

    @Test
    void findByEmailWithEmptyInputReturnsEmpty() {
        assertTrue(repository.findByEmail(null).isEmpty());
        assertTrue(repository.findByEmail(" ").isEmpty());
        assertTrue(repository.findByEmail("nobody@test.com").isEmpty());
    }

    @Test
    void existsByEmail() {
        assertTrue(repository.existsByEmail("Admin@KompassGo.com"));
        assertFalse(repository.existsByEmail("nobody@test.com"));
    }

    @Test
    void saveStoresTheUserAndSetsTheGeneratedId() {
        User ivo = new User("Ivo", "Ivić", "Ivo@Test.com", "hash");

        repository.save(ivo);

        assertTrue(ivo.getId() > 3);
        User saved = repository.findById(ivo.getId()).orElseThrow();
        assertEquals("ivo@test.com", saved.getEmail());
        assertEquals("hash", saved.getPasswordHash());
    }

    @Test
    void findByIdOfMissingUserReturnsEmpty() {
        assertTrue(repository.findById(999).isEmpty());
    }

    @Test
    void updateChangesTheStoredUser() {
        User ana = repository.findByEmail("ana@kompassgo.com").orElseThrow();
        ana.setFirstName("Ana Marija");
        ana.setTravelMode(TravelMode.WALKING);

        repository.update(ana);

        User reloaded = repository.findById(ana.getId()).orElseThrow();
        assertEquals("Ana Marija", reloaded.getFirstName());
        assertEquals(TravelMode.WALKING, reloaded.getTravelMode());
    }

    @Test
    void updateOfMissingUserThrows() {
        User ghost = new User(999, "No", "Body", "ghost@test.com", "hash", "USER", "CAR", null);

        assertThrows(RepositoryException.class, () -> repository.update(ghost));
    }

    @Test
    void deleteByIdRemovesTheUser() {
        User ivo = new User("Ivo", "Ivić", "ivo@test.com", "hash");
        repository.save(ivo);

        repository.deleteById(ivo.getId());

        assertFalse(repository.existsByEmail("ivo@test.com"));
    }

    @Test
    void deleteOfMissingUserThrows() {
        assertThrows(RepositoryException.class, () -> repository.deleteById(999));
    }
}