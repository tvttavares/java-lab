# Module 5: Date and Time

This module uses the `java.time` API introduced in Java 8, including useful
additions from later Java releases. Its examples use fixed inputs so results are
reproducible, and are grouped by topic in the source and test directories.
The lab builds with **JDK 25** and the Gradle wrapper configured by Java
Essentials; Java 8 compatibility is not a requirement.

## Run the examples

From `java-essentials` in PowerShell:

```powershell
.\gradlew.bat :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.local.LocalDateExamples
.\gradlew.bat :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.local.LocalDateTimeExamples
.\gradlew.bat :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.instant.InstantExamples
.\gradlew.bat :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.zones.ZoneExamples
.\gradlew.bat :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.formatting.FormattingExamples
.\gradlew.bat :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.amounts.DurationPeriodExamples
.\gradlew.bat :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.DateTimeExamples
.\gradlew.bat :module-05-date-time:test
```

For macOS/Linux, use `sh gradlew` in place of `.\gradlew.bat`. The original
`DateTimeExamples` remains available as a short overview and legacy API
comparison.

## Choosing a type

| Type | Represents | Typical use |
| --- | --- | --- |
| `LocalDate` | Date without a time or zone | Birthday or calendar date |
| `LocalTime` | Time without a date or zone | Daily opening time |
| `LocalDateTime` | Date and time without a zone or offset | Local appointment before its zone is known |
| `Instant` | A point on the global timeline | Timestamp of an event |
| `ZoneId` | Time-zone rules, or a fixed-offset zone | `America/New_York`, `Asia/Tokyo`, or UTC |
| `ZoneOffset` | A fixed offset from UTC | `-04:00` |
| `ZonedDateTime` | Local date-time with a zone and resolved offset | An appointment in a specific region |
| `Duration` | Elapsed time in seconds and nanoseconds | Time between two instants |
| `Period` | Calendar years, months, and days | Date-based calendar difference |

`LocalDateTime` is **not** an instant: without zone or offset information it
doesn't identify a unique point on the timeline. `ZonedDateTime` can identify
an instant through its resolved offset, while preserving the region's zone
rules. `OffsetDateTime` is another option when an offset is known but a
region's rules are not needed.

These types and `DateTimeFormatter` are immutable: methods such as `plusDays`
return a new value and leave the original unchanged. Store the returned value.

## LocalDate

`LocalDateExamples` creates and parses dates, then demonstrates
`plusMonths`, `plusDays`, `minusDays`, `withDayOfMonth`, `getDayOfWeek`,
`getYear`, `getMonthValue`, `getDayOfMonth`, `isLeapYear`, `isBefore`, and
`TemporalAdjusters.next`. Other useful operations include
`plusDays`, `plusYears`, `minusMonths`, and `isAfter`.

```java
LocalDate original = LocalDate.of(2024, 1, 31);
LocalDate nextMonth = original.plusMonths(1); // 2024-02-29
```

When adding months, Java adjusts an invalid day to the last valid day of the
target month. This means that adding and subtracting a month is not always
reversible. For today's date use `LocalDate.now(zone)` with an explicit
`ZoneId`; using `now()` without a zone relies on the machine's default zone.

## LocalDateTime and LocalTime

`LocalDateTimeExamples` parses an ISO local date-time, combines a `LocalDate`
and `LocalTime`, and demonstrates `plusHours`, `minusMinutes`, `withHour`,
`toLocalDate`, `toLocalTime`, and `isAfter`. Other useful methods include
`plusDays`, `plusSeconds`, and `withMinute`. Arithmetic can cross midnight:
adding 16 hours to `2025-03-15T10:30` gives `2025-03-16T02:30`.

To turn a local date-time into an instant, supply a zone or offset explicitly
and consider daylight-saving transitions:

```java
LocalDateTime local = LocalDateTime.parse("2025-03-15T10:30:00");
ZonedDateTime zoned = local.atZone(ZoneId.of("America/New_York"));
Instant instant = zoned.toInstant();
```

## Instant

`InstantExamples` parses an ISO-8601 UTC timestamp, adds and subtracts elapsed
time, compares instants, and converts epoch milliseconds. `Z` in
`2025-03-15T14:30:00Z` indicates UTC. `Instant.now()` reads the system clock;
for reproducible tests, use a fixed `Clock` or a fixed instant instead. The
examples call `LocalDate.now(clock)`, `LocalDateTime.now(clock)`, and
`Instant.now(clock)` with a `Clock.fixed` value: local values depend on the
clock's zone, but the instant does not. In production, `Clock.system(zone)` can
provide a live clock with an explicit zone.

An ISO timestamp can also contain an offset: parsing
`2022-07-20T01:30:26-03:00` produces the same instant as
`2022-07-20T04:30:26Z`. An `Instant` represents the resulting moment, not the
original textual offset.

An instant can represent nanosecond precision; converting to epoch milliseconds
loses any sub-millisecond precision. `Instant` is not a calendar date in a
particular region: convert it with `instant.atZone(zone)` before asking for
local calendar fields. `Instant.plus(1, ChronoUnit.DAYS)` means exactly 24 hours;
it does not follow a region's calendar or daylight-saving changes. Calendar
units such as months and years are not supported by `Instant.plus`.

## ZoneId and ZonedDateTime

`ZoneExamples` converts a single instant to New York and Tokyo. Use region IDs
such as `ZoneId.of("America/New_York")` for locations whose offset can change.
A `ZoneOffset`, such as `ZoneOffset.ofHours(-4)`, is fixed and is not a
substitute for a region's changing rules.

```java
ZonedDateTime newYork = instant.atZone(ZoneId.of("America/New_York"));
ZonedDateTime tokyo = newYork.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
```

`withZoneSameInstant` preserves the instant and adjusts the local clock.
`withZoneSameLocal` tries to preserve the local clock instead and generally
changes the instant. Useful methods include `getZone`, `getOffset`,
`toInstant`, `toLocalDateTime`, `plusDays`, and `minusHours`.
`LocalDate.ofInstant(instant, zone)` and `LocalDateTime.ofInstant(instant, zone)`
extract local fields directly. `LocalDate.ofInstant` was added in Java 9; in
Java 8 use `instant.atZone(zone).toLocalDate()` instead. The same instant can
fall on different calendar dates in different zones.

### Daylight-saving gaps and overlaps

Some local times do not exist when the clock jumps forward; others occur twice
when it falls back. `ZoneId.getRules().getValidOffsets(local)` returns no
offsets for a gap, one for an ordinary time, and two for an overlap.
`local.atZone(zone)` resolves a gap by moving the local time forward by the gap
length, and normally selects the earlier offset in an overlap. Use
`withLaterOffsetAtOverlap()` to choose the later offset when appropriate.
For strict validation of an offset at a local time, use
`ZonedDateTime.ofStrict(local, offset, zone)`, which rejects invalid
combinations. Applications should choose their handling policy explicitly.

Region time-zone rules can change; the examples use fixed historical dates but
still depend on the time-zone database installed with the JDK.

## Parsing and formatting

`FormattingExamples` demonstrates ISO formatters and a custom formatter:

```java
DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.US)
        .withResolverStyle(ResolverStyle.STRICT);
LocalDate date = LocalDate.parse("15/03/2025", format);
String text = date.format(format);
```

Common pattern letters include `uuuu` (year), `MM` (month), `dd` (day), `HH`
(24-hour clock), `mm` (minutes), and `ss` (seconds). Uppercase `M` and lowercase
`m` are different; use `uuuu`, not week-based `YYYY`, for ordinary calendar
dates with strict parsing. Use an explicit `Locale` for month or day names.
Invalid input throws `DateTimeParseException`. Date/time formatters are
immutable and thread-safe, unlike `SimpleDateFormat`.

The examples also parse a local date-time using `dd/MM/uuuu HH:mm`, and format
an `Instant` with `formatter.withZone(zone)`. A formatter needs a zone to obtain
local calendar fields from an instant; `DateTimeFormatter.ISO_INSTANT` formats
the instant in UTC directly.

## Duration, Period, and elapsed days

`DurationPeriodExamples` compares elapsed time and calendar time:

- `Duration.between(startInstant, endInstant)` measures elapsed seconds and
  nanoseconds. It can be negative when the end is before the start. Use
  `toMinutes`, `toHours`, and `toDays` to obtain whole units.
- `Period.between(startDate, endDate)` gives a calendar-based combination of
  years, months, and days. Its day component is **not** the total days between
  the two dates.
- `ChronoUnit.DAYS.between(startDate, endDate)` gives the total number of days
  between two dates; the end date is not counted as an extra day.

The examples also use `Duration.between` on two `LocalDateTime` values and on
`LocalDate` values converted with `atStartOfDay()`. These calculations compare
local fields without a time zone; they do **not** establish elapsed time on the
global timeline. For real elapsed time across zone changes or daylight-saving
transitions, resolve the values in an appropriate zone and compare their
instants or zoned date-times. `Duration.toDays()` counts whole 24-hour days.

Across New York's 2025 spring clock change, adding one calendar day to noon
keeps noon on the next date but advances 23 elapsed hours. Adding
`Duration.ofHours(24)` advances exactly 24 hours and lands at 13:00 local time.
Choose calendar or elapsed arithmetic based on the requirement.

## Legacy APIs

The original `DateTimeExamples` shows `java.util.Date` and `Calendar` only for
recognizing older code. Convert `Date` to and from an `Instant` using
`date.toInstant()` and `Date.from(instant)`; choose an explicit `ZoneId` when
converting an instant into local fields. Prefer `java.time` in new code.
