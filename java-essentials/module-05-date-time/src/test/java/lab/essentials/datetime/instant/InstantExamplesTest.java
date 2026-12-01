package lab.essentials.datetime.instant;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InstantExamplesTest {
    @Test
    void addsSecondsAndConvertsEpochMilliseconds() {
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");

        assertEquals(Instant.parse("2025-03-15T14:31:30Z"),
                InstantExamples.addSeconds(instant, 90));
        assertEquals(instant, InstantExamples.fromEpochMilliseconds(instant.toEpochMilli()));
        assertEquals(Instant.parse("1970-01-01T00:00:00Z"), InstantExamples.fromEpochMilliseconds(0));
    }

    @Test
    void parsesOffsetsAsTheSameInstantAndReadsAFixedClock() {
        Instant expected = Instant.parse("2022-07-20T04:30:26Z");
        Clock clock = Clock.fixed(expected, ZoneId.of("Asia/Tokyo"));

        assertEquals(expected, Instant.parse("2022-07-20T01:30:26-03:00"));
        assertEquals(expected, InstantExamples.now(clock));
    }
}
