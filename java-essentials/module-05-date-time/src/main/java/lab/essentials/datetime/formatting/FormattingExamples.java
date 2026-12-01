package lab.essentials.datetime.formatting;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

public class FormattingExamples {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM uuuu HH:mm", Locale.US);
    private static final DateTimeFormatter NUMERIC_DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm", Locale.US)
                    .withResolverStyle(ResolverStyle.STRICT);

    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMAT);
    }

    public static LocalDate parseDate(String text) {
        return LocalDate.parse(text, DATE_FORMAT);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMAT);
    }

    public static LocalDateTime parseDateTime(String text) {
        return LocalDateTime.parse(text, NUMERIC_DATE_TIME_FORMAT);
    }

    public static String formatInstant(Instant instant, ZoneId zone) {
        return NUMERIC_DATE_TIME_FORMAT.withZone(zone).format(instant);
    }

    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2025, 3, 15);
        LocalDateTime dateTime = LocalDateTime.of(2025, 3, 15, 10, 30);
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");

        System.out.println("ISO date: " + date.format(DateTimeFormatter.ISO_LOCAL_DATE));
        System.out.println("custom date: " + formatDate(date));
        System.out.println("parsed custom date: " + parseDate("15/03/2025"));
        System.out.println("English date and time: " + formatDateTime(dateTime));
        System.out.println("numeric date and time: " + dateTime.format(NUMERIC_DATE_TIME_FORMAT));
        System.out.println("parsed numeric date and time: " + parseDateTime("15/03/2025 10:30"));
        System.out.println("instant in New York: " + formatInstant(instant, ZoneId.of("America/New_York")));
        System.out.println("ISO instant: " + DateTimeFormatter.ISO_INSTANT.format(instant));
        System.out.println("ISO date and time: " + dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }
}
