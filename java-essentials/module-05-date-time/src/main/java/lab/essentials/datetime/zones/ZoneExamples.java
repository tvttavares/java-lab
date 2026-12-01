package lab.essentials.datetime.zones;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

public class ZoneExamples {
    public static ZonedDateTime convertInstant(Instant instant, ZoneId zone) {
        return instant.atZone(zone);
    }

    public static ZonedDateTime convertZone(ZonedDateTime dateTime, ZoneId target) {
        return dateTime.withZoneSameInstant(target);
    }

    public static LocalDate localDate(Instant instant, ZoneId zone) {
        return LocalDate.ofInstant(instant, zone);
    }

    public static LocalDateTime localDateTime(Instant instant, ZoneId zone) {
        return LocalDateTime.ofInstant(instant, zone);
    }

    public static List<ZoneOffset> validOffsets(LocalDateTime localDateTime, ZoneId zone) {
        return zone.getRules().getValidOffsets(localDateTime);
    }

    public static void main(String[] args) {
        ZoneId newYork = ZoneId.of("America/New_York");
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        Instant instant = Instant.parse("2025-03-15T14:30:00Z");
        ZonedDateTime inNewYork = convertInstant(instant, newYork);
        ZonedDateTime inTokyo = convertZone(inNewYork, tokyo);
        LocalDateTime springGap = LocalDateTime.of(2025, 3, 9, 2, 30);
        LocalDateTime autumnOverlap = LocalDateTime.of(2025, 11, 2, 1, 30);

        System.out.println("New York: " + inNewYork);
        System.out.println("Tokyo, same instant: " + inTokyo);
        System.out.println("Tokyo local date: " + localDate(instant, tokyo));
        System.out.println("Tokyo local date-time: " + localDateTime(instant, tokyo));
        System.out.println("New York UTC offset: " + inNewYork.getOffset());
        System.out.println("next local day: " + inNewYork.plusDays(1));
        System.out.println("same instant in UTC: " + inNewYork.toInstant());
        System.out.println("valid offsets during spring gap: " + validOffsets(springGap, newYork));
        System.out.println("valid offsets during autumn overlap: " + validOffsets(autumnOverlap, newYork));
        System.out.println("spring gap resolved by atZone: " + springGap.atZone(newYork));
    }
}
