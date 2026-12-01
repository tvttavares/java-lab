package lab.essentials.datetime.amounts;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public class DurationPeriodExamples {
    public static Duration elapsed(Instant start, Instant end) {
        return Duration.between(start, end);
    }

    public static Period calendarDifference(LocalDate start, LocalDate end) {
        return Period.between(start, end);
    }

    public static long daysBetween(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end);
    }

    public static Duration betweenLocalDateTimes(LocalDateTime start, LocalDateTime end) {
        return Duration.between(start, end);
    }

    public static Duration betweenDateMidnights(LocalDate start, LocalDate end) {
        return betweenLocalDateTimes(start.atStartOfDay(), end.atStartOfDay());
    }

    public static void main(String[] args) {
        Instant start = Instant.parse("2025-03-15T14:30:00Z");
        Instant end = start.plus(Duration.ofHours(2)).plus(Duration.ofMinutes(30));
        LocalDate firstDate = LocalDate.of(2024, 1, 31);
        LocalDate secondDate = LocalDate.of(2024, 3, 2);
        LocalDateTime local = LocalDateTime.of(2025, 3, 15, 10, 30);
        ZonedDateTime beforeDst = ZonedDateTime.of(2025, 3, 8, 12, 0, 0, 0,
                ZoneId.of("America/New_York"));

        System.out.println("elapsed duration: " + elapsed(start, end));
        System.out.println("elapsed minutes: " + elapsed(start, end).toMinutes());
        System.out.println("days between local midnights: "
                + betweenDateMidnights(firstDate.minusDays(7), firstDate).toDays());
        System.out.println("days between local date-times: "
                + betweenLocalDateTimes(local.minusDays(7), local).toDays());
        System.out.println("negative duration days: " + elapsed(start, start.minus(7, ChronoUnit.DAYS)).toDays());
        System.out.println("calendar period: " + calendarDifference(firstDate, secondDate));
        System.out.println("total days between dates: " + daysBetween(firstDate, secondDate));
        System.out.println("plus one calendar day across DST: " + beforeDst.plusDays(1));
        System.out.println("plus 24 hours across DST: " + beforeDst.plus(Duration.ofHours(24)));
    }
}
