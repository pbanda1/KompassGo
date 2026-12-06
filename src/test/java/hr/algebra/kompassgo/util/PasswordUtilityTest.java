package hr.algebra.kompassgo.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilityTest {

    @Test
    void hashIsBcryptAndNotThePlainPassword() {
        String hash = PasswordUtility.hash("Secret123!");
        assertNotEquals("Secret123!", hash);
        assertTrue(hash.startsWith("$2a$12$"));
        assertEquals(60, hash.length());
    }

    @Test
    void samePasswordGivesDifferentHashes() {
        assertNotEquals(PasswordUtility.hash("Secret123!"), PasswordUtility.hash("Secret123!"));
    }

    @Test
    void verifyAcceptsCorrectAndRejectsWrongPassword() {
        String hash = PasswordUtility.hash("Secret123!");

        assertTrue(PasswordUtility.verify("Secret123!", hash));
        assertFalse(PasswordUtility.verify("secret123!", hash));
    }

    @Test
    void verifyReturnsFalseForInvalidInput() {
        assertFalse(PasswordUtility.verify("Secret123!", "not-a-hash"));
        assertFalse(PasswordUtility.verify(null, "x"));
        assertFalse(PasswordUtility.verify("Secret123!", null));
    }

    @Test
    void hashRejectsEmptyPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtility.hash(""));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtility.hash(null));
    }
}
