# Module 8: Exceptions

Exceptions communicate abnormal conditions and transfer control to a handler.
This module explores the Java exception hierarchy, propagation, checked and
unchecked exceptions, `try`/`catch`/`finally`, custom exceptions, causes, and
resource cleanup. File handling is covered separately in
[Module 9](../module-09-files/README.md).

The usual Java terms are **checked** and **unchecked** exception.

## Run the examples

Install JDK 25 as described in the [Java Essentials setup](../README.md#setup).
From `java-essentials` in PowerShell:

```powershell
.\gradlew.bat :module-08-exceptions:runExample -PmainClass=lab.essentials.exceptions.flow.ExceptionFlow
.\gradlew.bat :module-08-exceptions:runExample -PmainClass=lab.essentials.exceptions.validation.ReservationExample
.\gradlew.bat :module-08-exceptions:runExample -PmainClass=lab.essentials.exceptions.resources.ResourceExample
.\gradlew.bat :module-08-exceptions:test
```

On macOS/Linux replace `.\gradlew.bat` with `sh gradlew`. Examples deliberately
print handled errors and stack traces to standard error. Source and tests are
grouped into `flow`, `validation`, and `resources`.

## Exception hierarchy

![Java throwable hierarchy with checked and unchecked branches](docs/images/exception-hierarchy.svg)

The arrows point from a subclass to its superclass. This is a selection of
types, not the complete hierarchy, and includes examples from this module.

```mermaid
classDiagram
    Throwable <|-- Error
    Throwable <|-- Exception
    Exception <|-- RuntimeException
    Exception <|-- IOException
    Exception <|-- InvalidReservationException
    RuntimeException <|-- ArithmeticException
    RuntimeException <|-- IllegalArgumentException
    IllegalArgumentException <|-- InvalidGuestCountException
```

`Throwable` is the superclass of objects that can be thrown and caught.
`Exception` includes both checked exceptions and `RuntimeException`.
`Error` represents serious conditions that applications generally should not
attempt to recover from, such as `OutOfMemoryError`. Both `Error` and
`RuntimeException` (including their subclasses) are **unchecked**.
Other `Exception` subclasses, such as `IOException` and this module's
`InvalidReservationException`, are **checked**. `Throwable` itself and direct
subclasses other than `Error` or `RuntimeException` are also checked.

This is a type hierarchy, not a single package tree: core exception classes
are in `java.lang`, while `IOException` is in `java.io` and our examples are
in the lab's own packages.

### Checked versus unchecked

| Category | Compiler requirement | Typical examples |
| --- | --- | --- |
| Checked | A method must catch a checked exception it can throw or declare it with `throws` | `IOException`, `InvalidReservationException` |
| Unchecked | No catch-or-declare requirement | `IllegalArgumentException`, `NullPointerException`, `ArithmeticException`, `Error` |

Checked does not mean “recoverable” in every situation, and unchecked does not
mean “unimportant”. The distinction is the compiler's catch-or-declare rule.
A checked exception may still be caught at a higher application boundary;
unchecked exceptions can be caught when a caller can handle them appropriately.
Do not routinely catch `Error`, `Throwable`, or broad `Exception` simply to
continue as if an operation succeeded.

## Throwing, propagation, and stack traces

`throw new IllegalArgumentException("...")` actually throws an exception.
`throws InvalidReservationException` in a method declaration tells callers
that a checked exception can escape. An exception stops normal execution of the
current path; Java searches enclosing handlers and then unwinds method frames
until a matching handler is found. If nothing handles it, the thread terminates
and its uncaught-exception handler reports it.

`ExceptionFlow.propagate` calls `divide`. For a zero divisor, `divide` catches
the `ArithmeticException`, records that the catch ran, and **rethrows the same
exception**; `finally` runs before it propagates to `main`. The printed stack
trace shows the exception type and message followed by frames indicating where
the exception was thrown and how calls reached it. Read the first relevant
application frame, then follow callers; a `Caused by` section identifies an
underlying failure.

## `try`, `catch`, and `finally`

```java
try {
    int result = numerator / denominator;
    System.out.println(result);
} catch (ArithmeticException exception) {
    System.err.println("Division failed: " + exception.getMessage());
} finally {
    System.out.println("Cleanup after the attempt");
}
```

The first matching catch handles the thrown object; order subtype catches
before their supertypes. A multi-catch such as
`catch (NumberFormatException | ArithmeticException e)` handles unrelated
alternatives in one block; alternatives cannot be subclasses of one another.

`finally` normally runs whether the `try` finishes normally, returns, or throws,
and after a matching `catch`. It is **not** an absolute guarantee under
process termination, JVM failure, or a program that never leaves the `try`.
If `finally` throws, or returns while an exception is propagating, it can
replace the original outcome; avoid returning from `finally` or accidentally
masking failures.

## Custom exceptions and domain validation

`Reservation` requires check-out to be after check-in. It validates both dates
*before* changing its state; an invalid update throws the custom checked
`InvalidReservationException`, leaving the existing reservation intact. The
constructor and update method declare the checked exception so the caller
must catch or propagate it.

`ReservationParser` translates a `DateTimeParseException` into an
`InvalidReservationException` and passes the original exception as the cause.
The caller can report a domain-level message and still inspect the underlying
cause. A date order failure is already an `InvalidReservationException` and
does not acquire an artificial parsing cause.

`GuestCount` demonstrates the other choice: its invalid value throws
`InvalidGuestCountException`, an unchecked subclass of
`IllegalArgumentException`. The compiler does not force callers to catch it.
This distinction illustrates API design, not a claim that one category is
always the right choice for user input. Null arguments in these examples are
programmer errors and throw `NullPointerException`.

Prefer meaningful exception types and messages, preserve causes when
translating failures, and document the failure contract. Do not encode
unrelated failures as a generic success value or swallow exceptions in an empty
catch. Catch at the boundary that has enough context to recover or report,
and avoid logging and rethrowing the same error at every layer.

## Try-with-resources and suppressed failures

`ResourceExample.DemoResource` is an in-memory `AutoCloseable`, not a file.
`try (resource)` invokes `close()` even if the body throws. If the body and
`close()` both throw, the body exception remains primary and the close failure
is available via `getSuppressed()`. If only `close()` throws, its exception
propagates. Multiple resources are closed in reverse declaration order.

Try-with-resources is generally preferable to manual `finally` cleanup for
`AutoCloseable` resources. File streams, readers and writers will be studied in
[Module 9](../module-09-files/README.md). Do not assume closing a resource is
the same as garbage collection.
