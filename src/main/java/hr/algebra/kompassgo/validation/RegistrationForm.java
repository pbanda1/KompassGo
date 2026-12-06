package hr.algebra.kompassgo.validation;

// What the user typed on the registration screen (SCRUM-10). Plain data, no JavaFX.
public record RegistrationForm(String firstName,
                               String lastName,
                               String email,
                               String password,
                               String repeatPassword) {
}