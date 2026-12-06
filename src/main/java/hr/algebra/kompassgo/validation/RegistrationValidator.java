package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo.model.enums.RegistrationField;

import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Pattern;

// Checks the registration form field by field (SCRUM-10).
// Returns one message per broken field, so the screen can show each message under its own field.
public class RegistrationValidator {

    // limits come from the AppUser table (FirstName/LastName VARCHAR(50), Email VARCHAR(100))
    static final int NAME_MAX = 50;
    static final int EMAIL_MAX = 100;
    static final int PASSWORD_MIN = 8;
    static final int PASSWORD_MAX = 72; // BCrypt uses only the first 72 bytes

    // something@something.something, without spaces
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public Map<RegistrationField, String> validate(RegistrationForm form) {
        Map<RegistrationField, String> errors = new EnumMap<>(RegistrationField.class);

        checkName(form.firstName(), "Ime", RegistrationField.FIRST_NAME, errors);
        checkName(form.lastName(), "Prezime", RegistrationField.LAST_NAME, errors);

        String email = trim(form.email());
        if (email.isEmpty()) {
            errors.put(RegistrationField.EMAIL, "E-mail je obavezan.");
        } else if (email.length() > EMAIL_MAX) {
            errors.put(RegistrationField.EMAIL, "E-mail može imati najviše " + EMAIL_MAX + " znakova.");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.put(RegistrationField.EMAIL, "Unesite ispravan e-mail, npr. ime.prezime@algebra.hr.");
        }

        String password = form.password() == null ? "" : form.password();
        if (password.isEmpty()) {
            errors.put(RegistrationField.PASSWORD, "Lozinka je obavezna.");
        } else if (password.length() < PASSWORD_MIN) {
            errors.put(RegistrationField.PASSWORD, "Lozinka mora imati najmanje " + PASSWORD_MIN + " znakova.");
        } else if (password.length() > PASSWORD_MAX) {
            errors.put(RegistrationField.PASSWORD, "Lozinka može imati najviše " + PASSWORD_MAX + " znaka.");
        }

        String repeat = form.repeatPassword() == null ? "" : form.repeatPassword();
        if (repeat.isEmpty()) {
            errors.put(RegistrationField.REPEAT_PASSWORD, "Ponovite lozinku.");
        } else if (!repeat.equals(password)) {
            errors.put(RegistrationField.REPEAT_PASSWORD, "Lozinke se ne podudaraju.");
        }

        return errors;
    }

    private static void checkName(String value, String label, RegistrationField field, Map<RegistrationField, String> errors) {
        String name = trim(value);
        if (name.isEmpty()) {
            errors.put(field, label + " je obavezno.");
        } else if (name.length() > NAME_MAX) {
            errors.put(field, label + " može imati najviše " + NAME_MAX + " znakova.");
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}