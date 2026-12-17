# Java Lab

Java Lab is a collection of independent projects for learning and experimenting
with the Java language, its standard libraries, and related technologies. The
goal is to build a collection of examples that grows from beginner fundamentals
to advanced topics.

Each lab is separate and documents its own prerequisites and instructions.
Java labs use Gradle for builds and dependency management; Maven is not used
unless this repository's instructions are explicitly changed. SQL-only labs
can run directly with their documented database tools.

## Labs

| Project | Focus | Status |
| --- | --- | --- |
| [java-essentials](java-essentials/README.md) | Java language examples, object-oriented design, collections, JDBC, JPA/Hibernate, and Spring Boot | Started: modules 1–15 |
| libs-lab | Common Java libraries | Planned |
| aws-lab | AWS examples and integrations | Planned |
| [sql-lab](sql-lab/README.md) | MySQL queries, SQL fundamentals, and database exercises | Started: querying and transactions |

## Java Essentials

The first lab is `java-essentials`, a Gradle multi-project build organized into
independently runnable learning modules. The current starting scope is:

1. Fundamentals and environment
2. Syntax and control flow
3. Classes, objects, and encapsulation
4. Memory, arrays, and collections
5. Date and time
6. Enums and composition
7. Inheritance and polymorphism
8. Exceptions
9. Files and text I/O
10. Interfaces and design
11. Generics, sets, and maps
12. Functional programming and streams
13. JDBC, MySQL, and the DAO pattern
14. JPA/Hibernate and entity relationships
15. Spring Boot order API and H2

The [JDBC module](java-essentials/module-13-jdbc/README.md) uses plain JDBC and
a Docker Compose MySQL database; it does not use Spring or an ORM.
The [JPA/Hibernate module](java-essentials/module-14-jpa-hibernate/README.md)
uses a separate MySQL database and Jakarta Persistence, without Spring.
The [Spring Boot module](java-essentials/module-15-spring-orders/README.md)
builds a layered REST API with Spring Data JPA and an in-memory H2 database.
Later topics are documented in the Java
Essentials roadmap.
Examples and study notes are intended to grow as the topics are explored.

The [SQL Lab](sql-lab/README.md) is a separate MySQL learning environment with
its own Docker Compose service, dataset, and topic-based scripts.

See the [Java Essentials README](java-essentials/README.md) for JDK and Gradle
prerequisites, commands to run the examples, and the full study roadmap.

All documentation, examples, and identifiers in this repository are in English.