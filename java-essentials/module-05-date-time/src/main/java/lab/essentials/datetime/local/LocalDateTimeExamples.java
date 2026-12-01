package lab.essentials.datetime.local;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

public class LocalDateTimeExamples {
    public static LocalDateTime addHours(LocalDateTime dateTime, long hours) {
        return dateTime.plusHours(hours);
    }

    public static LocalDateTime combine(LocalDate date, LocalTime time) {
        return LocalDateTime.of(date, time);
    }

    public static LocalDateTime now(Clock clock) {
        return LocalDateTime.now(clock);
    }

    public static void main(String[] args) {
        LocalDateTime dateTime = LocalDateTime.parse("2025-03-15T10:30:00");
        LocalDateTime combined = combine(LocalDate.of(2025, 3, 15), LocalTime.of(10, 30));
        Clock clock = Clock.fixed(Instant.parse("2025-03-15T14:30:00Z"),
                ZoneId.of("America/New_York"));

        System.out.println("current local date-time with fixed clock: " + now(clock));
        System.out.println("parsed date-time: " + dateTime);
        System.out.println("combined date and time: " + combined);
        System.out.println("previous week: " + dateTime.minusDays(7));
        System.out.println("next week: " + dateTime.plusDays(7));
        System.out.println("plus 16 hours: " + addHours(dateTime, 16));
        System.out.println("minus 15 minutes: " + dateTime.minusMinutes(15));
        System.out.println("with hour 9: " + dateTime.withHour(9));
        System.out.println("date part: " + dateTime.toLocalDate());
        System.out.println("time part: " + dateTime.toLocalTime());
        System.out.println("hour/minute: " + dateTime.getHour() + "/" + dateTime.getMinute());
        System.out.println("after combined: " + dateTime.isAfter(combined));
    }
}
