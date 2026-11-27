# Java Versions Since Java 8

This guide highlights selected changes in each release, rather than listing
every change. Releases are cumulative: a later release generally includes
features from earlier releases, although APIs and tools can also be removed.

Since Java 9, feature releases have generally arrived every six months.
Long-term support (LTS) releases receive updates for longer, but support
periods, licensing, and update availability depend on the JDK vendor.
**Preview** features are not final, may change or be removed, and generally
require `--enable-preview` to compile and run. **Incubator** APIs are also
experimental and require explicitly enabling their modules.

This overview covers releases through November 2026. This lab uses a
**JDK 25** toolchain; installing a newer JDK alone does not replace that
requirement.

## LTS Releases

| Version | Release year |
| --- | --- |
| Java 25 | 2025 |
| Java 21 | 2023 |
| Java 17 | 2021 |
| Java 11 | 2018 |
| Java 8 | 2014 |

## Java 27

Released in September 2026.

- G1 became the default garbage collector in all environments.
- Compact object headers are enabled by default to reduce object memory usage.
- TLS 1.3 gained a post-quantum hybrid key exchange.
- Structured concurrency and primitive types in patterns continued as preview
  features.

## Java 26

Released in March 2026.

- The HTTP Client API gained HTTP/3 support.
- G1 garbage collection improved throughput by reducing synchronization.
- The obsolete Applet API was removed.
- Reflective mutation of `final` fields began producing warnings as part of a
  transition toward stronger restrictions.

## Java 25 (LTS)

Released in September 2025.

- Compact source files and instance `main` methods became permanent, allowing
  simpler introductory programs, such as this lab's `CompactHello`.
- Flexible constructor bodies allow statements before an explicit constructor
  invocation, subject to initialization rules.
- Module import declarations and scoped values became permanent.
- Structured concurrency remained a preview feature.

## Java 24

Released in March 2025.

- Stream Gatherers became permanent, enabling custom intermediate stream
  operations.
- The Class-File API became permanent for reading, generating, and transforming
  Java class files.
- Virtual threads can use `synchronized` without most of the pinning that
  previously limited scalability.
- The Security Manager was permanently disabled.

## Java 23

Released in September 2024.

- Markdown documentation comments became available using `///`.
- Primitive types in patterns, `instanceof`, and `switch` were introduced as a
  preview.
- The Z Garbage Collector (ZGC) used generational mode by default.

## Java 22

Released in March 2024.

- The Foreign Function & Memory API became permanent, allowing Java code to
  interact with native libraries and memory.
- Unnamed variables and patterns became permanent, using `_` where a value is
  intentionally unused.
- Multi-file source programs can be launched directly from source.

## Java 21 (LTS)

Released in September 2023.

- Virtual threads became permanent, making it easier to write scalable,
  thread-per-task applications.
- Record patterns and pattern matching for `switch` became permanent.
- Sequenced collections introduced consistent operations for ordered
  collections, such as accessing the first and last elements.
- Generational ZGC was introduced.

## Java 20

Released in March 2023.

- Virtual threads, record patterns, and pattern matching for `switch` continued
  in preview.
- Scoped values and structured concurrency were incubating APIs for sharing
  context and coordinating related concurrent tasks.

## Java 19

Released in September 2022.

- Virtual threads were introduced as a preview.
- Record patterns were introduced as a preview for extracting record components.
- The Foreign Function & Memory API and structured concurrency were available
  for feedback as preview and incubator features, respectively.

## Java 18

Released in March 2022.

- UTF-8 became the default charset for standard Java APIs, unless configured
  otherwise.
- A simple web server was added for serving static files during development.
- Java API documentation gained support for code snippets.

## Java 17 (LTS)

Released in September 2021.

- Sealed classes and interfaces became permanent, allowing a type to restrict
  which other types can extend or implement it.
- The enhanced pseudo-random number generator API introduced additional
  generators and interfaces.
- JDK internals became strongly encapsulated by default, which can affect
  libraries relying on internal APIs.

## Java 16

Released in March 2021.

- Records became permanent, providing concise classes for data carriers.
- Pattern matching for `instanceof` became permanent, combining a type check
  with a variable declaration.
- The packaging tool `jpackage` became permanent for creating native
  application packages.

## Java 15

Released in September 2020.

- Text blocks became permanent, simplifying multiline string literals.
- Sealed classes were introduced as a preview.
- The Nashorn JavaScript engine was removed from the JDK.

## Java 14

Released in March 2020.

- Switch expressions became permanent, allowing `switch` to produce a value.
- Records and pattern matching for `instanceof` were introduced as previews.
- Helpful NullPointerExceptions provide more detail about the null reference
  that caused an exception.

## Java 13

Released in September 2019.

- Text blocks were introduced as a preview.
- The second preview of switch expressions introduced `yield` for returning a
  value from a switch block.
- ZGC added the ability to return unused heap memory to the operating system.

## Java 12

Released in March 2019.

- Switch expressions were introduced as a preview.
- The G1 garbage collector gained improvements, including returning unused heap
  memory to the operating system more promptly when idle.
- `String` gained useful methods such as `indent` and `transform`.

## Java 11 (LTS)

Released in September 2018.

- The HTTP Client API became permanent, supporting HTTP/1.1 and HTTP/2.
- New `String` and `Files` methods simplify common text and file operations.
- Java EE and CORBA modules were removed from the JDK; applications that need
  those APIs must obtain suitable dependencies separately.
- Single-file source programs can be launched directly with `java`.

## Java 10

Released in March 2018.

- Local-variable type inference introduced `var`, letting the compiler infer
  the type of an initialized local variable.
- Collection APIs gained `copyOf` methods for creating unmodifiable copies.
- Garbage-collection improvements included parallel full GC for G1.

## Java 9

Released in September 2017.

- The Java Platform Module System introduced named modules and the `module-info.java`
  descriptor.
- `List.of`, `Set.of`, and `Map.of` added convenient unmodifiable collection
  factories.
- JShell introduced an interactive Java REPL.
- G1 became the default garbage collector for server configurations.

## Java 8 (LTS)

Released in March 2014.

- Lambda expressions and method references made it easier to pass behavior as
  data.
- The Streams API introduced declarative operations on sequences of data.
- The `java.time` API added modern date and time types.
- Interfaces gained default and static methods.

## References

- [OpenJDK JDK projects and release details](https://openjdk.org/projects/jdk/)
- [Java 8 feature list](https://openjdk.org/projects/jdk8/features)
- [Oracle Java SE support roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)
- [Preview features](https://openjdk.org/jeps/12) and
  [incubator modules](https://openjdk.org/jeps/11)
