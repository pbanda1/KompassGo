package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo.model.enums.RegistrationField;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationValidatorTest {

    private final RegistrationValidator validator = new RegistrationValidator();

    private static RegistrationForm valid() {
        return new RegistrationForm("Ivo", "Ivić", "ivo.ivic@algebra.hr", "Secret123!", "Secret123!");
    }

    @Test
    void validFormHasNoErrors() {
        assertTrue(validator.validate(valid()).isEmpty());
    }

    @Test
    void emptyFormReportsEveryField() {
        Map<RegistrationField, String> errors = validator.validate(new RegistrationForm("", " ", null, "", ""));

        assertEquals(5, errors.size());
    }

    @Test
    void nameLongerThan50IsRejected() {
        RegistrationForm form = new RegistrationForm("a".repeat(51), "Ivić", "ivo@test.com", "Secret123!", "Secret123!");

        assertTrue(validator.validate(form).containsKey(RegistrationField.FIRST_NAME));
    }

    @Test
    void invalidEmailIsRejected() {
        for (String email : new String[]{"ivo", "ivo@", "ivo@test", "ivo test@test.com"}) {
            RegistrationForm form = new RegistrationForm("Ivo", "Ivić", email, "Secret123!", "Secret123!");

            assertTrue(validator.validate(form).containsKey(RegistrationField.EMAIL), "should reject: " + email);
        }
    }

    @Test
    void shortPasswordIsRejected() {
        RegistrationForm form = new RegistrationForm("Ivo", "Ivić", "ivo@test.com", "Kratka1", "Kratka1");

        assertTrue(validator.validate(form).containsKey(RegistrationField.PASSWORD));
    }

    @Test
    void passwordOfExactly8CharactersIsAccepted() {
        RegistrationForm form = new RegistrationForm("Ivo", "Ivić", "ivo@test.com", "12345678", "12345678");

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void differentRepeatPasswordIsRejected() {
        RegistrationForm form = new RegistrationForm("Ivo", "Ivić", "ivo@test.com", "Secret123!", "Secret123?");

        Map<RegistrationField, String> errors = validator.validate(form);

        assertEquals(1, errors.size());
        assertEquals("Lozinke se ne podudaraju.", errors.get(RegistrationField.REPEAT_PASSWORD));
    }

    @Test
    void onlyTheBrokenFieldIsReported() {
        RegistrationForm form = new RegistrationForm("Ivo", "", "ivo@test.com", "Secret123!", "Secret123!");

        assertEquals(Map.of(RegistrationField.LAST_NAME, "Prezime je obavezno."), validator.validate(form));
    }
}