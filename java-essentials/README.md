# Java Essentials

A Gradle multi-project lab for learning Java by running and extending small,
focused examples. The first five modules are a starting point, not an exhaustive
course: add exercises and examples as you study each topic.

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
sh gradlew :module-03-objects:runExample -PmainClass=lab.essentials.objects.TriangleExamples
sh gradlew :module-04-memory-collections:runExample -PmainClass=lab.essentials.memory.CollectionExamples
sh gradlew :module-05-date-time:runExample -PmainClass=lab.essentials.datetime.DateTimeExamples
```

Use the same `runExample` task and the fully qualified class name to run any
other example with a `main` method. `CompactHello` is intentionally in the
unnamed package: it demonstrates Java 25 compact source files. Run
`lab.essentials.syntax.InputOutput` to try interactive `Scanner` input.

## Study modules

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
   triangles, a record, and an encapsulated account with overloaded
   constructors, validation and static members. Expand with access modifiers
   (`public`, `protected`, package-private and `private`) and delegation.
4. **Memory, arrays and collections** (`module-04-memory-collections`):
   primitive and reference values, Java's pass-by-value semantics, `null`,
   arrays, a matrix, boxing, lists and conditional removal. References can point
   to mutable objects, but Java passes copies of references, not variables by
   reference. The garbage collector reclaims unreachable objects. Compare
   `ArrayList` and `LinkedList` and explore local scope in further exercises.
5. **Date and time** (`module-05-date-time`): ISO dates, instants, time zones,
   formatting, durations and a legacy Date/Calendar example. Prefer `java.time`
   for new code; the legacy types are included for reading older code.

The tests are examples of expected behavior and can be extended with course
exercises. Date/time examples use fixed inputs so results are reproducible.

## Roadmap

6. Enums and composition.
7. Inheritance and polymorphism.
8. Exceptions and files, including modern `Path` and `Files`.
9. Interfaces, dependency injection and design.
10. Generics, sets and maps.
11. Functional programming and streams.
12. Practical persistence projects: JDBC, JPA/Spring Boot and MongoDB; optional
    chess and JavaFX exercises. Prefer starting with JPA/Spring Boot and use JDBC
    to understand the underlying mechanics.

Review modules 1-2 as needed, spend time on OO and design in modules 3-9, then
study collections and streams before the practical projects. Git and GitHub
practice is optional. Before adding framework examples, check current versions;
use Docker or a current hosting option rather than relying on Heroku's former
free plan.
