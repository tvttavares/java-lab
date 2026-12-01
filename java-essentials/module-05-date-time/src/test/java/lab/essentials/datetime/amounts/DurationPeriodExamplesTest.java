package lab.essentials.datetime.amounts;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DurationPeriodExamplesTest {
    @Test
    void calculatesElapsedTimeAndCalendarDifferences() {
        Instant start = Instant.parse("2025-03-15T14:30:00Z");
        Instant end = Instant.parse("2025-03-15T17:00:00Z");
        LocalDate firstDate = LocalDate.of(2024, 1, 31);
        LocalDate secondDate = LocalDate.of(2024, 3, 2);

        assertEquals(Duration.ofMinutes(150), DurationPeriodExamples.elapsed(start, end));
        assertEquals(Duration.ofMinutes(-150), DurationPeriodExamples.elapsed(end, start));
        assertEquals(Period.of(0, 1, 2), DurationPeriodExamples.calendarDifference(firstDate, secondDate));
        assertEquals(31, DurationPeriodExamples.daysBetween(firstDate, secondDate));
    }

    @Test
    void calendarDayAndTwentyFourHoursDifferAcrossDst() {
        ZonedDateTime before = ZonedDateTime.of(2025, 3, 8, 12, 0, 0, 0,
                ZoneId.of("America/New_York"));
        ZonedDateTime calendarDay = before.plusDays(1);
        ZonedDateTime twentyFourHours = before.plus(Duration.ofHours(24));

        assertEquals(12, calendarDay.getHour());
        assertEquals(13, twentyFourHours.getHour());
        assertEquals(Duration.ofHours(23), Duration.between(before, calendarDay));
        assertEquals(Duration.ofHours(24), Duration.between(before, twentyFourHours));
    }

    @Test
    void calculatesDifferencesBetweenLocalMidnightsAndDateTimes() {
        LocalDate date = LocalDate.of(2025, 3, 15);
        LocalDateTime dateTime = date.atTime(10, 30);

        assertEquals(Duration.ofDays(7), DurationPeriodExamples.betweenDateMidnights(date.minusDays(7), date));
        assertEquals(Duration.ofDays(7),
                DurationPeriodExamples.betweenLocalDateTimes(dateTime.minusDays(7), dateTime));
        assertEquals(Duration.ofDays(-7),
                DurationPeriodExamples.betweenLocalDateTimes(dateTime, dateTime.minusDays(7)));
    }
}
