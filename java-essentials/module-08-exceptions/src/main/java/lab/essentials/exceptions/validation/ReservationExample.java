package lab.essentials.exceptions.validation;

import java.time.LocalDate;

public class ReservationExample {
    public static void main(String[] args) {
        try {
            new GuestCount(0);
        } catch (InvalidGuestCountException exception) {
            System.err.println("Invalid guest count: " + exception.getMessage());
        }
        try {
            Reservation reservation = ReservationParser.parse("2025-03-15", "2025-03-18");
            System.out.println("Nights: " + reservation.nights());
            try {
                reservation.updateDates(LocalDate.of(2025, 3, 20), LocalDate.of(2025, 3, 19));
            } catch (InvalidReservationException exception) {
                System.out.println("Update rejected: " + exception.getMessage());
            }
            System.out.println("Original reservation remains: " + reservation.checkIn() + " to "
                    + reservation.checkOut());
            ReservationParser.parse("not-a-date", "2025-03-18");
        } catch (InvalidReservationException exception) {
            System.err.println("Reservation rejected: " + exception.getMessage());
            exception.printStackTrace(System.err);
        }
    }
}
