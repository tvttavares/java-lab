package lab.essentials.exceptions.validation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public class ReservationParser {
    public static Reservation parse(String checkIn, String checkOut) throws InvalidReservationException {
        Objects.requireNonNull(checkIn, "checkIn");
        Objects.requireNonNull(checkOut, "checkOut");
        try {
            return new Reservation(LocalDate.parse(checkIn), LocalDate.parse(checkOut));
        } catch (DateTimeParseException exception) {
            throw new InvalidReservationException("Dates must use ISO format yyyy-MM-dd", exception);
        }
    }
}
