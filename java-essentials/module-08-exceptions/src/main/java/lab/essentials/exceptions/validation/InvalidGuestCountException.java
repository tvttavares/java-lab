package lab.essentials.exceptions.validation;

public class InvalidGuestCountException extends IllegalArgumentException {
    public InvalidGuestCountException(int count) {
        super("Guest count must be positive: " + count);
    }
}
