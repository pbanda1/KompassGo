package hr.algebra.kompassgo.exception;

// Thrown when user input breaks a business rule; the message is shown to the user.
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}