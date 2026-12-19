# Java Essentials

A Gradle multi-project lab for learning Java by running and extending small,
focused examples. Modules 1–15 are implemented, from language fundamentals
through functional programming, JDBC, plain JPA/Hibernate, and Spring Boot.
This is a growing learning repository, not an exhaustive course: examples and
exercises can be extended as each topic is studied.

For a release-by-release overview, see [Java versions since Java 8](java-versions.md).

## Setup

- Install a **JDK 25** distribution and set `JAVA_HOME` to its installation
  directory. Java 25 is an LTS release and supports the finalized compact
  source file and instance `main` syntax used here. A newer JDK alone is not
  sufficient unless a JDK 25 toolchain is also installed.
- Import `java-essentials` as a Gradle project in your IDE. Configure the IDE to
  use JDK 25, and use its debugger to step through the examples.
- The Gradle Wrapper downloads the configured Gradle distribution on first use;
  dependencies are resolved from Maven Central **by Gradle**. No separate Gradle
  installation is required.

From `java-essentials`, run the examples below. On Windows PowerShell use
`.\gradlew.bat` instead of `sh gradlew`.

```shell
sh gradlew test
sh gradlew :module-01-fundamentals:runExample -PmainClass=lab.essentials.fundamentals.HelloWorld
sh gradlew :module-01-fundamentals:runExample -PmainClass=CompactHello
sh gradlew :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.ArithmeticOperators
sh gradlew :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.ControlFlow
sh gradlew :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.CastingExamples
sh gradlew :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.ConditionalsAndOperators
sh gradlew :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.BitwiseOperators
sh gradlew :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.Loops
sh gradlew :module-02-syntax:runExample -PmainClass=lab.essentials.syntax.Strings
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.geometry.TriangleExamples
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.constructors.ConstructorExamples
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.methods.MethodOverloadingExamples
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.constructors.ObjectArguments
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.members.StaticMembersExamples
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.members.AccessModifierExamples
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.methods.ToStringOverrideExample
sh gradlew :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.references.DefaultValues
sh gradlew :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.references.ReferenceExamples
sh gradlew :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.references.ScopeExamples
sh gradlew :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.arrays.ArrayExamples
sh gradlew :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.collections.CollectionExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.DateTimeExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.local.LocalDateExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.local.LocalDateTimeExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.instant.InstantExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.zones.ZoneExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.formatting.FormattingExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.amounts.DurationPeriodExamples
sh gradlew :module-06-enums-composition:runExample -PmainClass=lab.essentials.composition.worker.WorkerExample
sh gradlew :module-06-enums-composition:runExample -PmainClass=lab.essentials.composition.order.OrderExample
sh gradlew :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.payroll.PayrollExample
sh gradlew :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.shapes.ShapeExample
sh gradlew :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.access.AccessExample
sh gradlew :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.dispatch.DispatchExample
sh gradlew :module-07-inheritance-polymorphism:runExample -PmainClass=lab.essentials.inheritance.finality.FinalExamples
sh gradlew :module-08-exceptions:runExample -PmainClass=lab.essentials.exceptions.flow.ExceptionFlow
sh gradlew :module-08-exceptions:runExample -PmainClass=lab.essentials.exceptions.validation.ReservationExample
sh gradlew :module-08-exceptions:runExample -PmainClass=lab.essentials.exceptions.resources.ResourceExample
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.notification.NotificationExample
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.defaults.DefaultMethodsExample
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.devices.DeviceExample
sh gradlew :module-10-interfaces:runExample -PmainClass=lab.essentials.interfaces.ordering.OrderingExample
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.generics.GenericExamples
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.equality.EqualityExample
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.sets.SetExamples
sh gradlew :module-11-generics-collections:runExample -PmainClass=lab.essentials.collections.maps.MapExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.lambdas.LambdaExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.interfaces.FunctionalInterfacesExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.ordering.ComparatorExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.streams.StreamExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.streams.StreamLifecycleExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.conditionals.TernaryExamples
```

Module 13 adds a Docker-based MySQL lab. Its
[JDBC guide](module-13-jdbc/README.md) explains the separate database setup,
environment variables, runnable examples, and opt-in integration tests. The
ordinary `test` task does not require MySQL.

Module 14 provides a separate [JPA/Hibernate lab](module-14-jpa-hibernate/README.md)
with its own MySQL database, entity relationships, and CRUD examples, without
Spring. Its MySQL integration tests are also opt-in.

Module 15 is a standalone [Spring Boot orders API](module-15-spring-orders/README.md)
with an in-memory H2 database. Run `sh gradlew :module-15-spring-orders:bootRun`
from this directory; Docker and MySQL are not required.

Use the same `runExample` task and the fully qualified class name to run any
other example with a `main` method. `CompactHello` is intentionally in the
unnamed package: it demonstrates Java 25 compact source files. Run
`lab.essentials.syntax.InputOutput` to try interactive `Scanner` input.

## Implemented modules

1. **Fundamentals and environment** (`module-01-fundamentals`): traditional and
   compact Hello World, Java's source-to-bytecode-to-JVM flow, JDK and runtime,
   packages, imports, classes, the application entry point and command-line
   arguments. See the [Module 1 guide](module-01-fundamentals/README.md) for
   `javap` instructions and exercises. An algorithm is a finite set of steps
   for a task. Java SE is the core platform; Jakarta EE builds enterprise
   specifications on it, and Java ME targets constrained devices.
2. **Syntax and control flow** (`module-02-syntax`): primitives, casts,
   arithmetic, Math, conditionals, switch expressions, loops, strings,
   StringBuilder, formatted output, Scanner and bitwise operators. The
   [Module 2 guide](module-02-syntax/README.md) explains variable declarations,
   primitive ranges and defaults, naming rules, and the JVM stack/heap mental
   model. Inspect loop state in a debugger or trace iterations on paper.
3. **Objects and classes** (`module-03-objects`): procedural and object-based
   triangles, a record, and an encapsulated account. Examples cover constructors,
   constructor chaining, object arguments, method overloading, a basic
   `toString` override, static members and access modifiers. See the
   [Module 3 guide](module-03-objects/README.md). Inheritance and polymorphism
   are covered in Module 7.
4. **Memory, arrays and collections** (`module-04-memory-collections`):
   primitive and reference values, Java's pass-by-value semantics, default
   values, local scope, garbage collection, vectors, matrices, and `List`,
   `ArrayList`, and `LinkedList`. The
   [Module 4 guide](module-04-memory-collections/README.md) includes stack/heap
   diagrams, examples, and collection tradeoffs. Garbage collection timing and
   physical JVM memory layout are implementation details.
5. **Date and time** (`module-05-date-time`): `java.time` examples for
   local dates and times, instants, time zones, formatting, durations, calendar
   periods and daylight-saving transitions. See the
   [Module 5 guide](module-05-date-time/README.md). Prefer `java.time` for new
   code; the legacy Date/Calendar example is included for reading older code.
6. **Enums and composition** (`module-06-enums-composition`): worker contracts
   and orders demonstrate enums, shared collaborators, and owned parts. The
   [Module 6 guide](module-06-enums-composition/README.md) includes UML
   diagrams, example calculations, and tests.
7. **Inheritance and polymorphism** (`module-07-inheritance-polymorphism`):
   abstract classes, overrides, casts, access modifiers and `final`, illustrated
   by payroll and shape hierarchies. See the
   [Module 7 guide](module-07-inheritance-polymorphism/README.md) for diagrams,
   explanations and exercises.
8. **Exceptions** (`module-08-exceptions`): exception hierarchy, checked and
   unchecked exceptions, propagation, custom exceptions, causes, and cleanup.
   The [Module 8 guide](module-08-exceptions/README.md) includes a hierarchy
   diagram and tested examples.
9. **Files and text I/O** (`module-09-files`): `File`, `Scanner`, readers,
   writers, try-with-resources, path manipulation, and NIO. The
   [Module 9 guide](module-09-files/README.md) provides safe sample commands
   with temporary files.
10. **Interfaces and design** (`module-10-interfaces`): contracts, default
    methods, constructor injection, composition, and sorting. The
    [Module 10 guide](module-10-interfaces/README.md) includes diagrams,
    comparisons and runnable examples.
11. **Generics, sets and maps** (`module-11-generics-collections`): generic
    types, wildcards, equality, hashing and collection implementations. The
    [Module 11 guide](module-11-generics-collections/README.md) includes
    contracts, tradeoffs, and runnable examples.
12. **Functional programming and streams** (`module-12-functional-programming`):
    lambdas, functional interfaces, method references, comparators, stream
    pipelines, collectors, and conditional expressions. See the
    [Module 12 guide](module-12-functional-programming/README.md).
13. **JDBC, MySQL, and DAO** (`module-13-jdbc`): plain JDBC connections,
    statements, prepared statements, result-set navigation, Seller/Department
    CRUD, generated keys, batches, and explicit commit/rollback transactions.
    The [Module 13 guide](module-13-jdbc/README.md) includes a single-container
    MySQL Compose setup and a DAO project without Spring or an ORM.
14. **JPA and Hibernate** (`module-14-jpa-hibernate`): plain Jakarta Persistence
    with Hibernate, entity lifecycle, dirty checking, one-to-one, one-to-many,
    many-to-many, cascading, orphan removal, fetch joins, and optimistic locking.
    See the [Module 14 guide](module-14-jpa-hibernate/README.md) for the separate
    MySQL Compose setup and examples. No Spring is used.
15. **Spring Boot and JPA** (`module-15-spring-orders`): a layered REST API with
    Spring MVC, Spring Data JPA, validation, exception handling, an H2 database,
    seeded order data, and automated HTTP and persistence tests. See the
    [Module 15 guide](module-15-spring-orders/README.md).

All fifteen modules are included as Gradle subprojects in `settings.gradle`.
Each module guide documents its topic, examples, and any module-specific
prerequisites. The tests are examples of expected behavior and can be extended
with course exercises. Date/time examples use fixed inputs so results are
reproducible.

## Roadmap

The next planned persistence topic is **MongoDB with Spring Boot**. Optional
future practice projects include a chess application for object-oriented
design and a JavaFX desktop application. These are ideas only; they are not
implemented modules yet.
