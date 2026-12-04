package lab.essentials.exceptions.validation;

public record GuestCount(int value) {
    public GuestCount {
        if (value <= 0) {
            throw new InvalidGuestCountException(value);
        }
    }
}
