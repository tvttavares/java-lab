package lab.essentials.exceptions.validation;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReservationTest {
    @Test
    void createsAndUpdatesAValidReservation() throws InvalidReservationException {
        Reservation reservation = ReservationParser.parse("2025-03-15", "2025-03-18");
        assertEquals(3, reservation.nights());
        reservation.updateDates(LocalDate.of(2025, 4, 1), LocalDate.of(2025, 4, 3));
        assertEquals(2, reservation.nights());
    }

    @Test
    void rejectsInvalidDatesWithoutChangingExistingState() throws InvalidReservationException {
        Reservation reservation = ReservationParser.parse("2025-03-15", "2025-03-18");
        InvalidReservationException exception = assertThrows(InvalidReservationException.class,
                () -> reservation.updateDates(LocalDate.of(2025, 3, 20), LocalDate.of(2025, 3, 20)));
        assertEquals("Check-out must be after check-in", exception.getMessage());
        assertNull(exception.getCause());
        assertEquals(LocalDate.of(2025, 3, 15), reservation.checkIn());
        assertEquals(LocalDate.of(2025, 3, 18), reservation.checkOut());
        assertThrows(InvalidReservationException.class,
                () -> ReservationParser.parse("2025-03-19", "2025-03-18"));
        assertThrows(NullPointerException.class, () -> reservation.updateDates(null, LocalDate.of(2025, 3, 18)));
    }

    @Test
    void wrapsTheParsingCauseWithoutHidingIt() {
        InvalidReservationException exception = assertThrows(InvalidReservationException.class,
                () -> ReservationParser.parse("not-a-date", "2025-03-18"));
        assertInstanceOf(DateTimeParseException.class, exception.getCause());
        assertThrows(NullPointerException.class, () -> ReservationParser.parse(null, "2025-03-18"));
    }

    @Test
    void customUncheckedExceptionReportsInvalidGuestCount() {
        assertEquals(2, new GuestCount(2).value());
        InvalidGuestCountException exception = assertThrows(InvalidGuestCountException.class,
                () -> new GuestCount(0));
        assertEquals("Guest count must be positive: 0", exception.getMessage());
        assertInstanceOf(IllegalArgumentException.class, exception);
    }
}
