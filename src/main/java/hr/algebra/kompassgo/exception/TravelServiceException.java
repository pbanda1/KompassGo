package hr.algebra.kompassgo.exception;

// The travel estimate could not be made: address not found or the external service is not responding
public class TravelServiceException extends RuntimeException {

    public TravelServiceException(String message) {
        super(message);
    }

    public TravelServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}