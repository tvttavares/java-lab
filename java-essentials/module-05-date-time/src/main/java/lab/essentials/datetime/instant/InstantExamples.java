package lab.essentials.datetime.instant;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

public class InstantExamples {
    public static Instant addSeconds(Instant instant, long seconds) {
        return instant.plusSeconds(seconds);
    }

    public static Instant fromEpochMilliseconds(long milliseconds) {
        return Instant.ofEpochMilli(milliseconds);
    }

    public static Instant now(Clock clock) {
        return Instant.now(clock);
    }

    public static void main(String[] args) {
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");
        Instant offsetInstant = Instant.parse("2022-07-20T01:30:26-03:00");
        Clock clock = Clock.fixed(instant, ZoneOffset.UTC);
        Instant nextDay = instant.plus(1, ChronoUnit.DAYS);

        System.out.println("current instant with fixed clock: " + now(clock));
        System.out.println("UTC instant: " + instant);
        System.out.println("parsed offset normalized to UTC: " + offsetInstant);
        System.out.println("previous week: " + instant.minus(7, ChronoUnit.DAYS));
        System.out.println("next week: " + instant.plus(7, ChronoUnit.DAYS));
        System.out.println("plus 90 seconds: " + addSeconds(instant, 90));
        System.out.println("minus one hour: " + instant.minus(1, ChronoUnit.HOURS));
        System.out.println("plus one 24-hour day: " + nextDay);
        System.out.println("epoch milliseconds: " + instant.toEpochMilli());
        System.out.println("epoch milliseconds round trip: " + fromEpochMilliseconds(instant.toEpochMilli()));
        System.out.println("before next day: " + instant.isBefore(nextDay));
    }
}
