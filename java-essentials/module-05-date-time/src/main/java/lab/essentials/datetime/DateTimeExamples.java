package lab.essentials.datetime;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DateTimeExamples {
    public static ZonedDateTime inZone(Instant instant, String zone) {
        return instant.atZone(ZoneId.of(zone));
    }

    public static void main(String[] args) {
        LocalDate date = LocalDate.parse("2025-03-15");
        LocalDateTime local = LocalDateTime.parse("2025-03-15T10:30:00");
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");
        ZonedDateTime newYork = inZone(instant, "America/New_York");
        ZonedDateTime tokyo = inZone(instant, "Asia/Tokyo");
        System.out.println("ISO date: " + date + ", local date-time: " + local);
        System.out.println("New York: " + newYork.format(DateTimeFormatter.ISO_ZONED_DATE_TIME));
        System.out.println("Tokyo: " + tokyo.format(DateTimeFormatter.ISO_ZONED_DATE_TIME));
        System.out.println("Hours until next day: " + Duration.between(instant, instant.plus(Duration.ofDays(1))).toHours());

        Date legacyDate = Date.from(instant);
        Calendar legacyCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        legacyCalendar.setTime(legacyDate);
        System.out.println("Legacy UTC year: " + legacyCalendar.get(Calendar.YEAR));
    }
}
