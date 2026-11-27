# Java Lab

Java Lab is a collection of independent projects for learning and experimenting
with the Java language, its standard libraries, and related technologies. The
goal is to build a collection of examples that grows from beginner fundamentals
to advanced topics.

Each lab is a separate project with its own build configuration, prerequisites,
and instructions. Use Gradle for builds and dependency management; Maven is not
used unless this repository's instructions are explicitly changed.

## Labs

| Project | Focus | Status |
| --- | --- | --- |
| [java-essentials](java-essentials/README.md) | Java language examples, object-oriented design, collections, and practical projects | Started: modules 1–5 |
| libs-lab | Common Java libraries | Planned |
| aws-lab | AWS examples and integrations | Planned |
| sql-lab | SQL and database examples | Planned |

## Java Essentials

The first lab is `java-essentials`, a Gradle multi-project build organized into
independently runnable learning modules. The current starting scope is:

1. Fundamentals and environment
2. Syntax and control flow
3. Classes, objects, and encapsulation
4. Memory, arrays, and collections
5. Date and time

Later topics, including enums, inheritance, exceptions, interfaces, generics,
streams, and persistence, are documented in the Java Essentials roadmap.
Examples and study notes are intended to grow as the topics are explored.

See the [Java Essentials README](java-essentials/README.md) for JDK and Gradle
prerequisites, commands to run the examples, and the full study roadmap. Module
1 also has a [fundamentals guide](java-essentials/module-01-fundamentals/README.md)
with an introduction to Java source, bytecode, the JVM, and `javap`.

All documentation, examples, and identifiers in this repository are in English.