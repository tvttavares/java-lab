package lab.essentials.datetime.formatting;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormattingExamplesTest {
    @Test
    void formatsAndParsesDatesWithExplicitLocale() {
        LocalDate date = LocalDate.of(2025, 3, 15);

        assertEquals("15/03/2025", FormattingExamples.formatDate(date));
        assertEquals(date, FormattingExamples.parseDate("15/03/2025"));
        assertEquals("15 Mar 2025 10:30",
                FormattingExamples.formatDateTime(LocalDateTime.of(2025, 3, 15, 10, 30)));
        assertThrows(DateTimeParseException.class, () -> FormattingExamples.parseDate("31/02/2025"));
        assertThrows(DateTimeParseException.class, () -> FormattingExamples.parseDate("invalid"));
    }

    @Test
    void parsesLocalDateTimesAndFormatsInstantsInAnExplicitZone() {
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");

        assertEquals(LocalDateTime.of(2025, 3, 15, 10, 30),
                FormattingExamples.parseDateTime("15/03/2025 10:30"));
        assertThrows(DateTimeParseException.class, () -> FormattingExamples.parseDateTime("31/02/2025 10:30"));
        assertEquals("15/03/2025 10:30", FormattingExamples.formatInstant(instant, ZoneId.of("America/New_York")));
        assertEquals("15/03/2025 23:30", FormattingExamples.formatInstant(instant, ZoneId.of("Asia/Tokyo")));
    }
}
