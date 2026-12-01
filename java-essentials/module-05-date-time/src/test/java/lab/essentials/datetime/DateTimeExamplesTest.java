package lab.essentials.datetime;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DateTimeExamplesTest {
    @Test
    void convertsTheSameInstantAcrossTimeZones() {
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");
        ZonedDateTime newYork = DateTimeExamples.inZone(instant, "America/New_York");
        ZonedDateTime tokyo = DateTimeExamples.inZone(instant, "Asia/Tokyo");
        assertEquals(LocalTime.of(10, 30), newYork.toLocalTime());
        assertEquals(LocalTime.of(23, 30), tokyo.toLocalTime());
        assertEquals(newYork.toInstant(), tokyo.toInstant());
        assertThrows(java.time.DateTimeException.class, () -> DateTimeExamples.inZone(instant, "not-a-zone"));
    }

    @Test
    void formatsIsoDates() {
        assertEquals("2025-03-15", LocalDate.of(2025, 3, 15).format(DateTimeFormatter.ISO_LOCAL_DATE));
    }
}
