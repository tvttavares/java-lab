# Module 12: Functional Programming and Streams

This module introduces behavior as values, Java's functional interfaces,
lambdas, method references, comparators, and stream pipelines. It builds on
[interfaces](../module-10-interfaces/README.md) and
[collections and generics](../module-11-generics-collections/README.md).
The examples use a small `Product` record with prices in integer cents, not
floating-point currency values.

## Setup and examples

Install **JDK 25** and use the shared Gradle wrapper as described in the
[Java Essentials setup](../README.md#setup). The module is a subproject of
that build and can be tested independently. From `java-essentials`:

```shell
sh gradlew :module-12-functional-programming:test
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.lambdas.LambdaExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.interfaces.FunctionalInterfacesExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.ordering.ComparatorExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.streams.StreamExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.streams.StreamLifecycleExamples
sh gradlew :module-12-functional-programming:runExample -PmainClass=lab.essentials.functional.conditionals.TernaryExamples
```

In Windows PowerShell, replace `sh gradlew` with `.\gradlew.bat` and quote the
property:

```powershell
.\gradlew.bat :module-12-functional-programming:test
.\gradlew.bat :module-12-functional-programming:runExample "-PmainClass=lab.essentials.functional.streams.StreamExamples"
```

The shared build uses Gradle and JUnit Jupiter. The examples introduce concepts
added in Java 8, but this lab targets Java 25; for example, records and
`Stream.toList()` are newer than Java 8.

## Functional interfaces and lambdas

A **functional interface** has one abstract method, although it may also have
default and static methods. `@FunctionalInterface` asks the compiler to check
that contract. A lambda supplies an implementation where a compatible target
type is expected:

```java
Formatter bracketed = value -> "[" + value + "]";
Formatter greeting = name -> {
    return "Hello, " + name;
};
String result = LambdaExamples.applyFormatter("Java", bracketed);
```

Expression lambdas return their expression; block lambdas use `return` when a
value is required. Parameter types are often inferred from the target interface.
A lambda can capture a local variable only when it is final or **effectively
final** (not reassigned). Capturing a reference does not make the referenced
object immutable. Lambdas can have side effects, but small, deterministic
functions with no shared mutation are easier to test and compose.

Java's standard interfaces in `java.util.function` include:

| Interface | Abstract method | Purpose |
| --- | --- | --- |
| `Predicate<T>` | `boolean test(T value)` | Decide whether a value matches |
| `Consumer<T>` | `void accept(T value)` | Perform an action on a value |
| `Function<T, R>` | `R apply(T value)` | Transform a value |
| `Supplier<T>` | `T get()` | Supply a value without an argument |
| `UnaryOperator<T>` | `T apply(T value)` | Transform a value to the same type |
| `BinaryOperator<T>` | `T apply(T left, T right)` | Combine two values of the same type |
| `BiPredicate<T, U>` | `boolean test(T left, U right)` | Test two values |
| `BiConsumer<T, U>` | `void accept(T left, U right)` | Act on two values |
| `BiFunction<T, U, R>` | `R apply(T left, U right)` | Transform two values |

`IntPredicate`, `IntUnaryOperator`, `IntFunction<R>` and similar `Long` and
`Double` variants work with primitives and can avoid boxing. The two-input
interfaces do not require both argument types to be the same. A supplier does
not promise a fresh or non-null value: the `ArrayList::new` supplier happens
to create a new list for each call.

`FunctionalInterfacesExamples.select` accepts a predicate and `visit`
accepts a consumer, separating iteration from the caller's behavior. The
`? super T` parameters accept operations defined for `T` or its supertypes.
For example:

```java
Predicate<String> longName = name -> name.length() >= 4;
Predicate<String> startsWithA = name -> name.startsWith("A");
List<String> selected = FunctionalInterfacesExamples.select(names,
        longName.and(startsWithA));
```

`and` and `or` short-circuit; `negate` reverses a result. `Consumer.andThen`
executes actions in order; an exception in the first prevents the second.
`first.andThen(second)` applies a function first and then the next function;
`second.compose(first)` expresses the same order. Exceptions propagate unless
handled, and standard interfaces generally do not declare checked exceptions.

## Method references

A method reference is shorthand for a compatible lambda; its target interface
determines the parameter and return types. The examples use:

| Kind | Example | Equivalent idea |
| --- | --- | --- |
| Static method | `Integer::parseInt` | `text -> Integer.parseInt(text)` |
| Instance method of a particular object | `separator::concat` | `text -> separator.concat(text)` |
| Instance method of an argument | `String::trim` | `text -> text.trim()` |
| Constructor | `StringBuilder::new` | `() -> new StringBuilder()` |

Select a lambda when it expresses the intent more clearly or requires
additional arguments or logic. `methodReferences` uses `Locale.ROOT` for
locale-independent uppercase output; ordinary case conversion without an
explicit locale depends on the default locale.

## Comparing and sorting

`Comparator` is a functional interface. `ComparatorExamples` compares products
by price with `comparingInt`, then breaks ties by name with `thenComparing`.
`reversed()` on the completed comparator reverses **both** criteria. The
stream sort returns a new result and does not reorder the source list; in
contrast, `List.sort` mutates the list. Comparators should be consistent and
transitive; in sorted sets and maps, comparison result zero determines
equivalence even if `equals` disagrees. See the Module 11 guide for details.

## Stream pipelines

A stream describes a sequence of computations, not a collection that stores
elements. A typical pipeline has a **source**, zero or more **intermediate
operations**, and a **terminal operation**:

```java
List<String> names = products.stream()                     // source
        .filter(product -> product.priceInCents() >= 2500) // intermediate
        .map(Product::name)                                // intermediate
        .sorted()                                          // intermediate
        .collect(Collectors.toList());                     // terminal
```

`StreamExamples.expensiveNamesWithStreams` compares this result to
`expensiveNamesWithLoops` for the same input, threshold, and alphabetical
ordering. For the sample products and threshold 2500, both return
`[Keyboard, Monitor, Mouse]`. The original list is unchanged. Choose the form
that makes the intent clearest; streams are not inherently faster.

### Intermediate operations

| Operation | Purpose |
| --- | --- |
| `filter` | Keep matching elements |
| `map` / `mapToInt` / `mapToLong` / `mapToDouble` | Transform elements, optionally into a primitive stream |
| `flatMap` | Flatten a stream of streams, as in `uniqueWords` |
| `distinct` | Remove duplicates using equality |
| `sorted` | Sort using natural order or a comparator |
| `skip` / `limit` | Drop a prefix / take at most a number of elements |
| `peek` | Observe elements during traversal, mainly for debugging |

Intermediate operations are **lazy**: traversal normally starts at a terminal
operation. `StreamLifecycleExamples` prints a message before its filter runs,
then `findFirst` stops after finding the first match. `sorted` and `distinct`
are stateful and may need to buffer elements. Short-circuiting operations can
avoid processing the entire source. Do not rely on `peek` for required side
effects: operations may be optimized away, including in some `count`
pipelines.

### Terminal operations and collectors

| Operation | Purpose |
| --- | --- |
| `collect` | Accumulate results with a collector |
| `toList` | Produce an unmodifiable list |
| `forEach` / `forEachOrdered` | Perform an action, optionally respecting encounter order |
| `count`, `min`, `max` | Count elements or find an extremum |
| `anyMatch`, `allMatch`, `noneMatch` | Short-circuiting boolean checks |
| `findFirst`, `findAny` | Find an element as an `Optional` |
| `reduce` | Combine elements with an associative operation |

For an empty stream, `anyMatch` is false and `allMatch` and `noneMatch` are
true; `min`, `max`, `findFirst` and identity-free `reduce` return empty
optionals. `findAny` need not return the first element, especially in
parallel. `forEach` does not guarantee encounter order on parallel streams;
`forEachOrdered` respects it when the stream has one.

`Collectors.toList()` makes no guarantee about the result's implementation or
mutability. `Stream.toList()` (Java 16+) instead returns an unmodifiable list.
Use `Collectors.toCollection(ArrayList::new)` if a mutable `ArrayList` is
required. `joining` combines strings; `partitioningBy` creates boolean groups;
`groupingBy` groups by a classifier. `namesByCategory` supplies a
`LinkedHashMap` and a downstream `mapping` collector so its sequential
pipeline preserves category and name encounter order. Without a chosen map
implementation, do not assume map iteration order.

`reduce(0, Integer::sum)` uses zero as the identity. Parallel reductions
require an associative accumulator and a genuine identity; subtraction is not
appropriate. The product total uses `mapToLong(...).sum()` so summing several
large integer prices does not overflow an `int`; a `long` can itself overflow
if the total is large enough.

### Optional, lifecycle, and parallelism

`Optional` represents a possibly absent result. Use `isEmpty`, `ifPresent`,
`map`, `orElse`, `orElseGet`, or `orElseThrow` according to the situation.
`orElse` evaluates its argument eagerly; `orElseGet` calls its supplier only
when the optional is empty. `Optional` is not a substitute for validating
inputs: the `Product` constructor rejects null names and categories.

A stream is single-use: after a terminal operation, obtain a new stream from
the source rather than reusing it. Do not modify the source while a pipeline
traverses it. Keep predicates and transformations non-interfering and
prefer stateless functions; avoid accumulating into shared mutable lists from
parallel `forEach`. Collectors and suitable reductions can handle accumulation.
Streams backed by I/O resources, such as `Files.lines`, must be closed, usually
with try-with-resources.

`parallelStream()` can divide work across threads, but has overhead and is not
automatically faster. Ordering, data size, source splitting, associative
operations, and thread safety matter. The lifecycle example uses a pure sum;
measure representative workloads before choosing parallel execution.

## Conditional (ternary) expressions

The conditional operator is `condition ? whenTrue : whenFalse`. It is an
expression, so it can produce a value for an assignment, return, or mapping:

```java
return priceInCents >= 5000 ? "premium" : "standard";
```

Only the selected branch is evaluated. Both branches must have compatible
types, and mixing primitives and wrapper types can trigger boxing or unboxing.
Use a regular `if` when branches perform complex work; avoid deeply nested
ternaries. The null fallback in `TernaryExamples` is a simple conditional,
not an `Optional`. `absoluteValue` uses `Math.negateExact` because the positive
counterpart of `Integer.MIN_VALUE` cannot fit in an `int`.

