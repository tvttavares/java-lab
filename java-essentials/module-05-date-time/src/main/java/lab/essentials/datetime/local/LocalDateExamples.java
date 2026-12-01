package lab.essentials.datetime.local;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

public class LocalDateExamples {
    public static LocalDate nextMonth(LocalDate date) {
        return date.plusMonths(1);
    }

    public static LocalDate nextMonday(LocalDate date) {
        return date.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }

    public static LocalDate today(Clock clock) {
        return LocalDate.now(clock);
    }

    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 1, 31);
        LocalDate parsed = LocalDate.parse("2024-02-29");
        Clock clock = Clock.fixed(Instant.parse("2025-03-15T14:30:00Z"),
                ZoneId.of("America/New_York"));

        System.out.println("today with fixed clock: " + today(clock));
        System.out.println("date: " + date);
        System.out.println("parsed leap day: " + parsed);
        System.out.println("previous week: " + date.minusDays(7));
        System.out.println("next week: " + date.plusDays(7));
        System.out.println("plus one month: " + nextMonth(date));
        System.out.println("minus ten days: " + date.minusDays(10));
        System.out.println("with day of month: " + date.withDayOfMonth(15));
        System.out.println("next Monday: " + nextMonday(date));
        System.out.println("day of week: " + date.getDayOfWeek());
        System.out.println("year/month/day: " + date.getYear() + "/" + date.getMonthValue()
                + "/" + date.getDayOfMonth());
        System.out.println("leap year: " + date.isLeapYear());
        System.out.println("before leap day: " + date.isBefore(parsed));
        System.out.println("original remains unchanged: " + date);
    }
}
