package hr.algebra.kompassgo.model.entity;

import hr.algebra.kompassgo.model.enums.Role;
import hr.algebra.kompassgo.model.enums.TravelMode;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

// UNIT test of the User entity: constructors, getters/setters, equals/hashCode and toString.
class UserTest {

    @Test
    void registrationConstructorSetsDefaults() {
        User user = new User("Ivo", "Ivić", "ivo@test.com", "hash");

        assertEquals(Role.USER, user.getRole());
        assertEquals(TravelMode.PUBLIC_TRANSPORT, user.getTravelMode());
        assertFalse(user.isAdmin());
        assertEquals("Ivo Ivić", user.getFullName());
    }

    @Test
    void databaseConstructorConvertsTextToEnums() {
        LocalDateTime created = LocalDateTime.of(2026, 12, 1, 10, 0);
        User admin = new User(1, "Admin", "System", "admin@test.com", "hash", "ADMIN", "CAR", created);

        assertEquals(1, admin.getId());
        assertTrue(admin.isAdmin());
        assertEquals(TravelMode.CAR, admin.getTravelMode());
        assertEquals(created, admin.getCreatedAt());
    }

    @Test
    void settersChangeEveryField() {
        User user = new User();
        LocalDateTime now = LocalDateTime.now();

        user.setFirstName("Ana");
        user.setLastName("Horvat");
        user.setEmail("ana@test.com");
        user.setPasswordHash("hash");
        user.setRole(Role.ADMIN);
        user.setTravelMode(TravelMode.BICYCLE);
        user.setCreatedAt(now);

        assertEquals("Ana", user.getFirstName());
        assertEquals("Horvat", user.getLastName());
        assertEquals("ana@test.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals(Role.ADMIN, user.getRole());
        assertEquals(TravelMode.BICYCLE, user.getTravelMode());
        assertEquals(now, user.getCreatedAt());
    }

    @Test
    void usersWithTheSameEmailAreEqual() {
        User a = new User("Ana", "Horvat", "ana@test.com", "hash1");
        User b = new User("Other", "Name", "ana@test.com", "hash2");
        User c = new User("Ana", "Horvat", "other@test.com", "hash1");

        assertEquals(a, a);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, "ana@test.com");
    }

    @Test
    void toStringNeverContainsThePasswordHash() {
        User user = new User("Ana", "Horvat", "ana@test.com", "$2a$secret");

        String text = user.toString();

        assertTrue(text.contains("ana@test.com"));
        assertFalse(text.contains("$2a$secret"));
    }

    @Test
    void roleHasADisplayName() {
        assertEquals("Administrator", Role.ADMIN.getDisplayName());
        assertEquals("User", Role.USER.toString());
    }
}