package lab.essentials.datetime.local;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocalDateExamplesTest {
    @Test
    void adjustsMonthEndsAndKeepsTheOriginalImmutable() {
        LocalDate original = LocalDate.of(2024, 1, 31);

        assertEquals(LocalDate.of(2024, 2, 29), LocalDateExamples.nextMonth(original));
        assertEquals(LocalDate.of(2024, 2, 5), LocalDateExamples.nextMonday(original));
        assertEquals(LocalDate.of(2024, 1, 31), original);
    }

    @Test
    void combinesDateAndTimeAndCrossesMidnight() {
        LocalDateTime value = LocalDateTimeExamples.combine(
                LocalDate.of(2025, 3, 15), LocalTime.of(10, 30));

        assertEquals(LocalDateTime.of(2025, 3, 16, 2, 30),
                LocalDateTimeExamples.addHours(value, 16));
        assertEquals(LocalDateTime.of(2025, 3, 15, 10, 30), value);
    }

    @Test
    void obtainsLocalDateAndTimeFromAnExplicitFixedClock() {
        Clock clock = Clock.fixed(Instant.parse("2025-03-16T01:30:00Z"),
                ZoneId.of("America/New_York"));

        assertEquals(LocalDate.of(2025, 3, 15), LocalDateExamples.today(clock));
        assertEquals(LocalDateTime.of(2025, 3, 15, 21, 30), LocalDateTimeExamples.now(clock));
    }
}
