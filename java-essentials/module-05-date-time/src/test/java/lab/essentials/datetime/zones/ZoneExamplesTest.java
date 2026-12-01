package lab.essentials.datetime.zones;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ZoneExamplesTest {
    @Test
    void convertsTheSameInstantAcrossZones() {
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");
        ZonedDateTime newYork = ZoneExamples.convertInstant(instant, ZoneId.of("America/New_York"));
        ZonedDateTime tokyo = ZoneExamples.convertZone(newYork, ZoneId.of("Asia/Tokyo"));

        assertEquals(LocalDateTime.of(2025, 3, 15, 10, 30), newYork.toLocalDateTime());
        assertEquals(LocalDateTime.of(2025, 3, 15, 23, 30), tokyo.toLocalDateTime());
        assertEquals(instant, tokyo.toInstant());
    }

    @Test
    void exposesDaylightSavingGapsAndOverlaps() {
        ZoneId zone = ZoneId.of("America/New_York");
        LocalDateTime gap = LocalDateTime.of(2025, 3, 9, 2, 30);
        LocalDateTime overlap = LocalDateTime.of(2025, 11, 2, 1, 30);

        assertEquals(Collections.emptyList(), ZoneExamples.validOffsets(gap, zone));
        assertEquals(LocalDateTime.of(2025, 3, 9, 3, 30), gap.atZone(zone).toLocalDateTime());
        assertEquals(Arrays.asList(ZoneOffset.ofHours(-4), ZoneOffset.ofHours(-5)),
                ZoneExamples.validOffsets(overlap, zone));
        assertEquals(ZoneOffset.ofHours(-4), overlap.atZone(zone).getOffset());
        assertEquals(ZoneOffset.ofHours(-5), overlap.atZone(zone).withLaterOffsetAtOverlap().getOffset());
    }

    @Test
    void convertsInstantsToLocalFieldsAcrossADateBoundary() {
        Instant instant = Instant.parse("2025-03-15T23:30:00Z");
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        ZoneId utc = ZoneOffset.UTC;

        assertEquals(LocalDate.of(2025, 3, 16), ZoneExamples.localDate(instant, tokyo));
        assertEquals(LocalDate.of(2025, 3, 15), ZoneExamples.localDate(instant, utc));
        assertEquals(LocalDateTime.of(2025, 3, 16, 8, 30), ZoneExamples.localDateTime(instant, tokyo));
    }
}
