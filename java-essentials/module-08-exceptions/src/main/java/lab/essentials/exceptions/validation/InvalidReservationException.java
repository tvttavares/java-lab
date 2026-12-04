package lab.essentials.exceptions.validation;

public class InvalidReservationException extends Exception {
    public InvalidReservationException(String message) {
        super(message);
    }

    public InvalidReservationException(String message, Throwable cause) {
        super(message, cause);
    }
}
